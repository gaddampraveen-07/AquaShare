import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { driverApi } from '../../services/aquashareService';
import BookingCard from '../../components/common/BookingCard';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { getErrorMessage } from '../../utils/formatters';

export default function DriverDeliveriesPage({ historyOnly = false }) {
  const [deliveries, setDeliveries] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      setDeliveries(await driverApi.getDeliveries());
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  const handleStatus = async (b, status) => {
    try {
      await driverApi.updateStatus(b.id, { status, remarks: `Updated by driver to ${status}` });
      toast.success(`Delivery ${b.bookingCode} marked ${status}`);
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  const list = deliveries.filter((d) =>
    historyOnly
      ? ['DELIVERED', 'DELIVERY_FAILED', 'CANCELLED'].includes(d.status)
      : !['DELIVERED', 'DELIVERY_FAILED', 'CANCELLED'].includes(d.status)
  );

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">{historyOnly ? 'Completed Delivery History' : 'Assigned Deliveries'}</h1>
          <p className="page-subtitle">Tap to advance delivery milestones</p>
        </div>
      </div>
      {list.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)', padding: '2rem' }}>
          No deliveries found.
        </div>
      ) : (
        <div className="grid grid-2">
          {list.map((b) => (
            <BookingCard
              key={b.id}
              booking={b}
              actions={
                !historyOnly && (
                  <>
                    {b.status === 'DRIVER_ASSIGNED' && (
                      <button type="button" className="btn btn-sm btn-primary" onClick={() => handleStatus(b, 'DISPATCHED')}>Mark Dispatched</button>
                    )}
                    {b.status === 'DISPATCHED' && (
                      <button type="button" className="btn btn-sm btn-primary" onClick={() => handleStatus(b, 'IN_TRANSIT')}>Mark In Transit</button>
                    )}
                    {b.status === 'IN_TRANSIT' && (
                      <button type="button" className="btn btn-sm btn-success" onClick={() => handleStatus(b, 'ARRIVED')}>Mark Arrived</button>
                    )}
                  </>
                )
              }
            />
          ))}
        </div>
      )}
    </div>
  );
}
