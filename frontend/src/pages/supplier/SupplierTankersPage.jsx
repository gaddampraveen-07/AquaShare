import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { Plus } from 'lucide-react';
import { supplierApi } from '../../services/aquashareService';
import DataTable from '../../components/common/DataTable';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatLitres, getErrorMessage } from '../../utils/formatters';

export default function SupplierTankersPage() {
  const [tankers, setTankers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showAdd, setShowAdd] = useState(false);
  const [form, setForm] = useState({ registrationNumber: '', capacityLitres: 5000, pricePerTrip: 1200 });

  const load = useCallback(async () => {
    setLoading(true);
    try {
      setTankers(await supplierApi.getTankers());
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  const handleAdd = async (e) => {
    e.preventDefault();
    try {
      await supplierApi.addTanker({ ...form, capacityLitres: Number(form.capacityLitres), pricePerTrip: Number(form.pricePerTrip) });
      toast.success('Tanker added to fleet');
      setShowAdd(false);
      setForm({ registrationNumber: '', capacityLitres: 5000, pricePerTrip: 1200 });
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const toggleMaintenance = async (t) => {
    try {
      await supplierApi.updateTanker(t.id, {
        capacityLitres: t.capacityLitres,
        pricePerTrip: t.pricePerTrip,
        status: !t.underMaintenance ? 'MAINTENANCE' : 'AVAILABLE',
        underMaintenance: !t.underMaintenance,
      });
      toast.success('Tanker status updated');
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Tanker Fleet Management</h1>
          <p className="page-subtitle">Configure water tanker capacities, trip pricing, and maintenance state</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => setShowAdd(true)}>
          <Plus size={16} /> Add Tanker
        </button>
      </div>

      <div className="card">
        <DataTable
          data={tankers}
          columns={[
            { header: 'Registration', accessor: 'registrationNumber' },
            { header: 'Capacity', render: (t) => formatLitres(t.capacityLitres), accessor: 'capacityLitres' },
            { header: 'Price / Trip', render: (t) => formatCurrency(t.pricePerTrip), accessor: 'pricePerTrip' },
            { header: 'Status', render: (t) => <span className={`badge ${t.underMaintenance ? 'badge-warning' : 'badge-success'}`}>{t.status}</span>, accessor: 'status' },
            {
              header: 'Action',
              render: (t) => (
                <button type="button" className="btn btn-sm btn-secondary" onClick={() => toggleMaintenance(t)}>
                  {t.underMaintenance ? 'Mark Available' : 'Set Maintenance'}
                </button>
              ),
              accessor: 'id',
            },
          ]}
        />
      </div>

      {showAdd && (
        <div className="modal-backdrop">
          <form className="modal-panel" onSubmit={handleAdd}>
            <h3 style={{ marginBottom: '1rem' }}>Add New Tanker</h3>
            <div className="form-group">
              <label className="form-label">Registration Number</label>
              <input required value={form.registrationNumber} onChange={(e) => setForm({ ...form, registrationNumber: e.target.value })} placeholder="TS09UB9999" />
            </div>
            <div className="form-group">
              <label className="form-label">Capacity (Litres)</label>
              <select value={form.capacityLitres} onChange={(e) => setForm({ ...form, capacityLitres: Number(e.target.value) })}>
                {[2000, 5000, 10000, 15000, 20000].map((c) => <option key={c} value={c}>{c} L</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Price Per Trip (₹)</label>
              <input type="number" min={100} required value={form.pricePerTrip} onChange={(e) => setForm({ ...form, pricePerTrip: e.target.value })} />
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem' }}>
              <button type="button" className="btn btn-secondary" onClick={() => setShowAdd(false)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Save Tanker</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
