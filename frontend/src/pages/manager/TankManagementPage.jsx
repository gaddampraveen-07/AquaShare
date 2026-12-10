import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { Plus } from 'lucide-react';
import { waterApi } from '../../services/aquashareService';
import { useManagerApartment } from './useManagerApartment';
import WaterLevelCard from '../../components/common/WaterLevelCard';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatDateTime, formatLitres, getErrorMessage } from '../../utils/formatters';

export default function TankManagementPage() {
  const { selectedApartment, loading: aptLoading } = useManagerApartment();
  const [tanks, setTanks] = useState([]);
  const [readings, setReadings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showAddTank, setShowAddTank] = useState(false);
  const [readingTank, setReadingTank] = useState(null);

  const [tankForm, setTankForm] = useState({ tankName: '', tankType: 'OVERHEAD', capacityLitres: 10000, currentLevelLitres: 5000, minThresholdLitres: 2000 });
  const [readingForm, setReadingForm] = useState({ levelLitres: '', consumptionLitres: '', municipalSupplyLitres: 0, tankerSupplyLitres: 0, sourceType: 'MANUAL', recordedAt: '', notes: '' });

  const loadData = useCallback(async () => {
    if (!selectedApartment) { setLoading(false); return; }
    setLoading(true);
    try {
      const list = await waterApi.getTanks(selectedApartment.id);
      setTanks(list);
      if (list.length > 0) {
        const rd = await waterApi.getReadings(list[0].id);
        setReadings(rd.content || []);
      }
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [selectedApartment]);

  useEffect(() => { loadData(); }, [loadData]);

  const handleAddTank = async (e) => {
    e.preventDefault();
    try {
      await waterApi.addTank(selectedApartment.id, tankForm);
      toast.success('Water tank added');
      setShowAddTank(false);
      loadData();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handleRecordReading = async (e) => {
    e.preventDefault();
    try {
      await waterApi.recordReading(readingTank.id, {
        levelLitres: Number(readingForm.levelLitres),
        consumptionLitres: readingForm.consumptionLitres !== '' ? Number(readingForm.consumptionLitres) : null,
        municipalSupplyLitres: Number(readingForm.municipalSupplyLitres || 0),
        tankerSupplyLitres: Number(readingForm.tankerSupplyLitres || 0),
        sourceType: readingForm.sourceType,
        recordedAt: readingForm.recordedAt ? new Date(readingForm.recordedAt).toISOString() : null,
        notes: readingForm.notes,
      });
      toast.success('Water reading recorded & prediction updated');
      setReadingTank(null);
      loadData();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handleToggleMaintenance = async (tank) => {
    try {
      await waterApi.updateMaintenance(tank.id, {
        underMaintenance: !tank.underMaintenance,
        maintenanceNotes: !tank.underMaintenance ? 'Scheduled tank cleaning/inspection' : 'Cleared for active service',
      });
      toast.success('Tank maintenance status updated');
      loadData();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (aptLoading || loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Water Tank Management</h1>
          <p className="page-subtitle">Configure tanks, log manual or future IoT readings, and manage maintenance</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => setShowAddTank(true)}>
          <Plus size={16} /> Add Water Tank
        </button>
      </div>

      <div className="grid grid-3" style={{ marginBottom: '1.5rem' }}>
        {tanks.map((t) => (
          <WaterLevelCard
            key={t.id}
            tank={t}
            onRecordReading={(tank) => {
              setReadingTank(tank);
              const localNow = new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 16);
              setReadingForm({ levelLitres: tank.currentLevelLitres, consumptionLitres: '', municipalSupplyLitres: 0, tankerSupplyLitres: 0, sourceType: 'MANUAL', recordedAt: localNow, notes: '' });
            }}
            onToggleMaintenance={handleToggleMaintenance}
          />
        ))}
      </div>

      <div className="card">
        <div className="card-title">Recent Water Level Readings</div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Tank</th><th>Level</th><th>Consumed</th><th>Municipal</th><th>Tanker</th><th>Source</th><th>Recorded At</th></tr>
            </thead>
            <tbody>
              {readings.map((r) => (
                <tr key={r.id}>
                  <td>{r.tankName}</td>
                  <td><strong>{formatLitres(r.levelLitres)}</strong></td>
                  <td>{formatLitres(r.consumptionLitres)}</td>
                  <td>{formatLitres(r.municipalSupplyLitres)}</td>
                  <td>{formatLitres(r.tankerSupplyLitres)}</td>
                  <td><span className="badge badge-muted">{r.sourceType}</span></td>
                  <td>{formatDateTime(r.recordedAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {showAddTank && (
        <div className="modal-backdrop">
          <form className="modal-panel" onSubmit={handleAddTank}>
            <h3 style={{ marginBottom: '1rem' }}>Add Water Tank</h3>
            <div className="form-group">
              <label className="form-label">Tank Name</label>
              <input required value={tankForm.tankName} onChange={(e) => setTankForm({ ...tankForm, tankName: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Type</label>
              <select value={tankForm.tankType} onChange={(e) => setTankForm({ ...tankForm, tankType: e.target.value })}>
                <option value="OVERHEAD">OVERHEAD</option>
                <option value="UNDERGROUND">UNDERGROUND</option>
              </select>
            </div>
            <div className="grid grid-3" style={{ gap: '0.6rem' }}>
              <div className="form-group">
                <label className="form-label">Capacity (L)</label>
                <input type="number" min={500} required value={tankForm.capacityLitres} onChange={(e) => setTankForm({ ...tankForm, capacityLitres: Number(e.target.value) })} />
              </div>
              <div className="form-group">
                <label className="form-label">Current (L)</label>
                <input type="number" min={0} required value={tankForm.currentLevelLitres} onChange={(e) => setTankForm({ ...tankForm, currentLevelLitres: Number(e.target.value) })} />
              </div>
              <div className="form-group">
                <label className="form-label">Min Threshold</label>
                <input type="number" min={0} required value={tankForm.minThresholdLitres} onChange={(e) => setTankForm({ ...tankForm, minThresholdLitres: Number(e.target.value) })} />
              </div>
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem' }}>
              <button type="button" className="btn btn-secondary" onClick={() => setShowAddTank(false)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Save Tank</button>
            </div>
          </form>
        </div>
      )}

      {readingTank && (
        <div className="modal-backdrop">
          <form className="modal-panel" onSubmit={handleRecordReading}>
            <h3 style={{ marginBottom: '0.35rem' }}>Record Water Reading — {readingTank.tankName}</h3>
            <p style={{ fontSize: '0.84rem', color: 'var(--text-muted)', marginBottom: '1rem' }}>
              Valid range: 0 to {formatLitres(readingTank.capacityLitres)}
            </p>
            <div className="grid grid-2" style={{ gap: '0.75rem' }}>
              <div className="form-group">
                <label className="form-label">Current Water Level (L)</label>
                <input type="number" min={0} max={readingTank.capacityLitres} required value={readingForm.levelLitres} onChange={(e) => setReadingForm({ ...readingForm, levelLitres: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Consumption (L, optional)</label>
                <input type="number" min={0} value={readingForm.consumptionLitres} onChange={(e) => setReadingForm({ ...readingForm, consumptionLitres: e.target.value })} placeholder="Auto-computed if blank" />
              </div>
            </div>
            <div className="grid grid-2" style={{ gap: '0.75rem' }}>
              <div className="form-group">
                <label className="form-label">Municipal Supply Added (L)</label>
                <input type="number" min={0} value={readingForm.municipalSupplyLitres} onChange={(e) => setReadingForm({ ...readingForm, municipalSupplyLitres: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Tanker Supply Added (L)</label>
                <input type="number" min={0} value={readingForm.tankerSupplyLitres} onChange={(e) => setReadingForm({ ...readingForm, tankerSupplyLitres: e.target.value })} />
              </div>
            </div>
            <div className="grid grid-2" style={{ gap: '0.75rem' }}>
              <div className="form-group">
                <label className="form-label">Measurement Date & Time</label>
                <input type="datetime-local" value={readingForm.recordedAt} onChange={(e) => setReadingForm({ ...readingForm, recordedAt: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Notes</label>
                <input value={readingForm.notes} onChange={(e) => setReadingForm({ ...readingForm, notes: e.target.value })} placeholder="Routine inspection..." />
              </div>
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem' }}>
              <button type="button" className="btn btn-secondary" onClick={() => setReadingTank(null)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Save Reading</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
