import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { Plus } from 'lucide-react';
import { bookingApi, sharedOrderApi } from '../../services/aquashareService';
import { useManagerApartment } from './useManagerApartment';
import SharedOrderCard from '../../components/common/SharedOrderCard';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { getErrorMessage } from '../../utils/formatters';

export default function SharedOrdersPage() {
  const { selectedApartment, loading: aptLoading } = useManagerApartment();
  const [orders, setOrders] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreate, setShowCreate] = useState(false);
  const [joinTarget, setJoinTarget] = useState(null);
  const [confirmTarget, setConfirmTarget] = useState(null);

  const [createForm, setCreateForm] = useState({ requestedLitres: 3000, scheduledDeliveryTime: '' });
  const [joinLitres, setJoinLitres] = useState(3000);
  const [selectedSupplierId, setSelectedSupplierId] = useState('');
  const [selectedTankerId, setSelectedTankerId] = useState('');

  const load = useCallback(async () => {
    if (!selectedApartment) { setLoading(false); return; }
    setLoading(true);
    try {
      const [nearby, sups] = await Promise.all([
        sharedOrderApi.getNearby(selectedApartment.id),
        bookingApi.getAvailableSuppliers(),
      ]);
      setOrders(nearby);
      setSuppliers(sups);
      if (sups.length > 0 && !selectedSupplierId) {
        setSelectedSupplierId(String(sups[0].id));
        const t = sups[0].tankers?.find((x) => !x.underMaintenance);
        if (t) setSelectedTankerId(String(t.id));
      }
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [selectedApartment, selectedSupplierId]);

  useEffect(() => {
    const d = new Date(Date.now() + 5 * 3600 * 1000);
    setCreateForm((f) => ({
      ...f,
      scheduledDeliveryTime: new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 16),
    }));
  }, []);

  useEffect(() => { load(); }, [load]);

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      await sharedOrderApi.create({
        apartmentId: selectedApartment.id,
        requestedLitres: Number(createForm.requestedLitres),
        scheduledDeliveryTime: new Date(createForm.scheduledDeliveryTime).toISOString(),
      });
      toast.success('Shared tanker order created & nearby apartments notified!');
      setShowCreate(false);
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handleJoin = async (e) => {
    e.preventDefault();
    try {
      await sharedOrderApi.join(joinTarget.id, { apartmentId: selectedApartment.id, requestedLitres: Number(joinLitres) });
      toast.success('Joined shared order! Cost shares recalculated.');
      setJoinTarget(null);
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handleLeave = async (order) => {
    try {
      await sharedOrderApi.leave(order.id, selectedApartment.id);
      toast.success('Left shared order');
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handleConfirm = async (e) => {
    e.preventDefault();
    try {
      await sharedOrderApi.confirm(confirmTarget.id, {
        apartmentId: selectedApartment.id,
        supplierId: Number(selectedSupplierId),
        tankerId: Number(selectedTankerId),
      });
      toast.success('Shared order confirmed and tanker booking assigned!');
      setConfirmTarget(null);
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (aptLoading || loading) return <LoadingSpinner />;

  const activeSupplier = suppliers.find((s) => String(s.id) === String(selectedSupplierId));

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Shared Tanker Ordering</h1>
          <p className="page-subtitle">Pool water demand with nearby communities to split 10,000L–20,000L tanker costs proportionally</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => setShowCreate(true)}>
          <Plus size={16} /> Start Shared Order
        </button>
      </div>

      {orders.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', padding: '2.5rem', color: 'var(--text-muted)' }}>
          No open shared orders nearby right now. Start one to invite neighboring apartments!
        </div>
      ) : (
        <div className="grid grid-2">
          {orders.map((o) => (
            <SharedOrderCard
              key={o.id}
              order={o}
              currentApartmentId={selectedApartment.id}
              onJoin={(ord) => setJoinTarget(ord)}
              onLeave={handleLeave}
              onConfirm={(ord) => setConfirmTarget(ord)}
            />
          ))}
        </div>
      )}

      {showCreate && (
        <div className="modal-backdrop">
          <form className="modal-panel" onSubmit={handleCreate}>
            <h3 style={{ marginBottom: '1rem' }}>Create Shared Tanker Request</h3>
            <div className="form-group">
              <label className="form-label">Your Apartment Need (Litres)</label>
              <input type="number" min={1000} max={20000} step={500} required value={createForm.requestedLitres} onChange={(e) => setCreateForm({ ...createForm, requestedLitres: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Scheduled Delivery Time</label>
              <input type="datetime-local" required value={createForm.scheduledDeliveryTime} onChange={(e) => setCreateForm({ ...createForm, scheduledDeliveryTime: e.target.value })} />
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem' }}>
              <button type="button" className="btn btn-secondary" onClick={() => setShowCreate(false)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Publish Shared Order</button>
            </div>
          </form>
        </div>
      )}

      {joinTarget && (
        <div className="modal-backdrop">
          <form className="modal-panel" onSubmit={handleJoin}>
            <h3 style={{ marginBottom: '0.75rem' }}>Join {joinTarget.orderCode}</h3>
            <div className="form-group">
              <label className="form-label">Your Required Quantity (Litres)</label>
              <input type="number" min={1000} step={500} required value={joinLitres} onChange={(e) => setJoinLitres(e.target.value)} />
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem' }}>
              <button type="button" className="btn btn-secondary" onClick={() => setJoinTarget(null)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Join Order</button>
            </div>
          </form>
        </div>
      )}

      {confirmTarget && (
        <div className="modal-backdrop">
          <form className="modal-panel" onSubmit={handleConfirm}>
            <h3 style={{ marginBottom: '0.75rem' }}>Confirm & Assign Tanker ({confirmTarget.totalRequestedLitres}L needed)</h3>
            <div className="form-group">
              <label className="form-label">Supplier</label>
              <select
                value={selectedSupplierId}
                onChange={(e) => {
                  setSelectedSupplierId(e.target.value);
                  const sup = suppliers.find((s) => String(s.id) === e.target.value);
                  const validTanker = sup?.tankers?.find((t) => !t.underMaintenance && t.capacityLitres >= confirmTarget.totalRequestedLitres);
                  setSelectedTankerId(validTanker ? String(validTanker.id) : '');
                }}
              >
                {suppliers.map((s) => <option key={s.id} value={s.id}>{s.businessName}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Tanker</label>
              <select required value={selectedTankerId} onChange={(e) => setSelectedTankerId(e.target.value)}>
                <option value="">Select compatible tanker</option>
                {(activeSupplier?.tankers || [])
                  .filter((t) => !t.underMaintenance && t.capacityLitres >= confirmTarget.totalRequestedLitres)
                  .map((t) => (
                    <option key={t.id} value={t.id}>{t.registrationNumber} ({t.capacityLitres}L — ₹{t.pricePerTrip})</option>
                  ))}
              </select>
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem' }}>
              <button type="button" className="btn btn-secondary" onClick={() => setConfirmTarget(null)}>Cancel</button>
              <button type="submit" className="btn btn-success">Confirm Order</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
