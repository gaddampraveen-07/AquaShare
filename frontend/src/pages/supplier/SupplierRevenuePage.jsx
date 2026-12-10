import { useEffect, useState } from 'react';
import { supplierApi } from '../../services/aquashareService';
import DataTable from '../../components/common/DataTable';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatDateTime, formatLitres } from '../../utils/formatters';

export default function SupplierRevenuePage() {
  const [dashboard, setDashboard] = useState(null);
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([supplierApi.getDashboard(), supplierApi.getBookings({ size: 50 })])
      .then(([d, b]) => {
        setDashboard(d);
        setBookings((b.content || []).filter((x) => x.status === 'DELIVERED'));
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Revenue & Customer Ratings</h1>
          <p className="page-subtitle">Completed deliveries, transaction totals, and supplier rating summary</p>
        </div>
      </div>

      <div className="grid grid-3" style={{ marginBottom: '1.25rem' }}>
        <div className="card">
          <div className="stat-label">Total Recorded Revenue</div>
          <div className="stat-value" style={{ color: 'var(--success)' }}>{formatCurrency(dashboard?.totalRevenue)}</div>
        </div>
        <div className="card">
          <div className="stat-label">Completed Deliveries</div>
          <div className="stat-value">{dashboard?.completedDeliveries}</div>
        </div>
        <div className="card">
          <div className="stat-label">Average Rating</div>
          <div className="stat-value">{dashboard?.averageRating} ★ ({dashboard?.supplier?.totalRatings} reviews)</div>
        </div>
      </div>

      <div className="card">
        <DataTable
          data={bookings}
          columns={[
            { header: 'Booking', accessor: 'bookingCode' },
            { header: 'Apartment', accessor: 'apartmentName' },
            { header: 'Delivered', render: (b) => formatLitres(b.actualDeliveredLitres || b.requestedQuantityLitres), accessor: 'requestedQuantityLitres' },
            { header: 'Amount', render: (b) => <strong>{formatCurrency(b.totalPrice)}</strong>, accessor: 'totalPrice' },
            { header: 'Delivered At', accessor: (b) => formatDateTime(b.deliveredAt) },
          ]}
        />
      </div>
    </div>
  );
}
