import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { bookingApi, supplierApi } from '../../services/aquashareService';
import BookingCard from '../../components/common/BookingCard';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { getErrorMessage } from '../../utils/formatters';

export default function SupplierBookingsPage({ mode = 'requests' }) {
  const [bookings, setBookings] = useState([]);
  const [drivers, setDrivers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [assignTarget, setAssignTarget] = useState(null);
  const [driverId, setDriverId] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [page, drv] = await Promise.all([
        supplierApi.getBookings({ size: 50 }),
        supplierApi.getDrivers(),
      ]);
      setBookings(page.content || []);
      setDrivers(drv);
      if (drv.length > 0 && !driverId) setDriverId(String(drv[0].id));
    } finally {
      setLoading(false);
    }
  }, [driverId]);

  useEffect(() => { load(); }, [load]);

  const handleStatus = async (booking, status) => {
    try {
      await bookingApi.updateStatus(booking.id, { status, remarks: `${status} by supplier` });
      toast.success(`Booking ${booking.bookingCode} marked ${status}`);
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handleAssignDriver = async (e) => {
    e.preventDefault();
    try {
      await bookingApi.assignDriver(assignTarget.id, Number(driverId));
      toast.success('Driver assigned');
      setAssignTarget(null);
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  const filtered = bookings.filter((b) => {
    if (mode === 'requests') return ['PENDING', 'ACCEPTED'].includes(b.status);
    if (mode === 'active') return ['DRIVER_ASSIGNED', 'DISPATCHED', 'IN_TRANSIT', 'ARRIVED'].includes(b.status);
    return ['DELIVERED', 'REJECTED', 'CANCELLED', 'DELIVERY_FAILED'].includes(b.status);
  });

  const titles = {
    requests: ['Incoming Booking Requests', 'Priority-ranked requests (Emergency requests float to top)'],
    active: ['Active Deliveries', 'Monitor driver assignments and transit progress'],
    history: ['Completed & Historical Bookings', 'Past deliveries, cancellations, and receipts'],
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">{titles[mode][0]}</h1>
          <p className="page-subtitle">{titles[mode][1]}</p>
        </div>
      </div>

      {filtered.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)', padding: '2rem' }}>
          No bookings in this view.
        </div>
      ) : (
        <div className="grid grid-2">
          {filtered.map((b) => (
            <BookingCard
              key={b.id}
              booking={b}
              actions={
                <>
                  {b.status === 'PENDING' && (
                    <>
                      <button type="button" className="btn btn-sm btn-success" onClick={() => handleStatus(b, 'ACCEPTED')}>Accept</button>
                      <button type="button" className="btn btn-sm btn-danger" onClick={() => handleStatus(b, 'REJECTED')}>Reject</button>
                    </>
                  )}
                  {b.status === 'ACCEPTED' && (
                    <button type="button" className="btn btn-sm btn-primary" onClick={() => setAssignTarget(b)}>Assign Driver</button>
                  )}
                </>
              }
            />
          ))}
        </div>
      )}

      {assignTarget && (
        <div className="modal-backdrop">
          <form className="modal-panel" onSubmit={handleAssignDriver}>
            <h3 style={{ marginBottom: '0.85rem' }}>Assign Driver to {assignTarget.bookingCode}</h3>
            <div className="form-group">
              <label className="form-label">Select Driver</label>
              <select required value={driverId} onChange={(e) => setDriverId(e.target.value)}>
                {drivers.map((d) => (
                  <option key={d.id} value={d.id}>{d.fullName} ({d.mobileNumber}) — {d.vehicleRegistration || 'No default tanker'}</option>
                ))}
              </select>
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem' }}>
              <button type="button" className="btn btn-secondary" onClick={() => setAssignTarget(null)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Assign Driver</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
