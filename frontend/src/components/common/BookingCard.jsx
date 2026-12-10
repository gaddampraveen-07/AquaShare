import { Calendar, Truck } from 'lucide-react';
import { formatCurrency, formatDateTime, formatLitres } from '../../utils/formatters';

const STATUS_BADGE = {
  DELIVERED: 'badge-success',
  PENDING: 'badge-warning',
  ACCEPTED: 'badge-info',
  DRIVER_ASSIGNED: 'badge-info',
  DISPATCHED: 'badge-info',
  IN_TRANSIT: 'badge-info',
  ARRIVED: 'badge-warning',
  CANCELLED: 'badge-muted',
  REJECTED: 'badge-danger',
  DELIVERY_FAILED: 'badge-danger',
};

export default function BookingCard({ booking, actions }) {
  return (
    <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.65rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.4rem' }}>
        <div style={{ fontWeight: 700 }}>{booking.bookingCode}</div>
        <div style={{ display: 'flex', gap: '0.4rem', alignItems: 'center' }}>
          {booking.priority === 'EMERGENCY' && <span className="badge badge-critical">EMERGENCY ({booking.priorityScore})</span>}
          <span className={`badge ${STATUS_BADGE[booking.status] || 'badge-muted'}`}>{booking.status}</span>
        </div>
      </div>

      <div style={{ fontSize: '0.88rem', color: 'var(--text-muted)' }}>
        <div><Truck size={14} style={{ verticalAlign: 'middle' }} /> {booking.supplierName} · {formatLitres(booking.requestedQuantityLitres)}</div>
        <div><Calendar size={14} style={{ verticalAlign: 'middle' }} /> Scheduled: {formatDateTime(booking.scheduledDeliveryTime)}</div>
        {booking.driverName && <div>Driver: {booking.driverName} ({booking.driverPhone})</div>}
        {booking.receiptNumber && <div>Receipt: <strong>{booking.receiptNumber}</strong></div>}
      </div>

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '0.25rem' }}>
        <span style={{ fontWeight: 700, color: 'var(--primary)' }}>{formatCurrency(booking.totalPrice)}</span>
        <div style={{ display: 'flex', gap: '0.45rem', flexWrap: 'wrap' }}>{actions}</div>
      </div>
    </div>
  );
}
