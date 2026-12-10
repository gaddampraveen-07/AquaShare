import { useEffect, useState } from 'react';
import { residentApi } from '../../services/aquashareService';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import BookingCard from '../../components/common/BookingCard';

export default function ResidentDeliveriesPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    residentApi.getDashboard().then(setData).finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;
  const list = data?.upcomingDeliveries || [];

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Upcoming Tanker Deliveries</h1>
          <p className="page-subtitle">Scheduled and in-transit water tankers for {data?.apartmentName}</p>
        </div>
      </div>
      {list.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)', padding: '2rem' }}>
          No upcoming tanker deliveries scheduled right now.
        </div>
      ) : (
        <div className="grid grid-2">
          {list.map((b) => <BookingCard key={b.id} booking={b} />)}
        </div>
      )}
    </div>
  );
}
