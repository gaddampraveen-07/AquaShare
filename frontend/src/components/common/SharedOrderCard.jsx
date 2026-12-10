import { Users } from 'lucide-react';
import { formatCurrency, formatDateTime, formatLitres } from '../../utils/formatters';

export default function SharedOrderCard({ order, currentApartmentId, onJoin, onLeave, onConfirm }) {
  const isMember = order.participants?.some((p) => p.apartmentId === currentApartmentId);
  const isInitiator = order.initiatorApartmentId === currentApartmentId;

  return (
    <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <div style={{ fontWeight: 700 }}>{order.orderCode}</div>
          <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
            Initiated by {order.initiatorApartmentName} {order.distanceKm != null ? `· ${order.distanceKm} km away` : ''}
          </div>
        </div>
        <span className={`badge ${order.status === 'OPEN' ? 'badge-info' : 'badge-success'}`}>{order.status}</span>
      </div>

      <div className="grid grid-3" style={{ gap: '0.6rem', background: 'var(--surface-alt)', padding: '0.75rem', borderRadius: 8 }}>
        <div>
          <div className="stat-label">Combined Need</div>
          <div style={{ fontWeight: 700 }}>{formatLitres(order.totalRequestedLitres)} / {formatLitres(order.recommendedCapacityLitres)}</div>
        </div>
        <div>
          <div className="stat-label">Est. Shared Cost</div>
          <div style={{ fontWeight: 700 }}>{formatCurrency(order.estimatedTotalCost)}</div>
        </div>
        <div>
          <div className="stat-label">Collective Savings</div>
          <div style={{ fontWeight: 700, color: 'var(--success)' }}>{formatCurrency(order.collectiveSavings)}</div>
        </div>
      </div>

      <div>
        <div style={{ fontSize: '0.82rem', fontWeight: 600, marginBottom: '0.35rem', display: 'flex', alignItems: 'center', gap: '0.35rem' }}>
          <Users size={14} /> Participants ({order.participants?.length || 0})
        </div>
        {order.participants?.map((p) => (
          <div key={p.id} style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.84rem', padding: '0.25rem 0', borderBottom: '1px dashed var(--border)' }}>
            <span>{p.apartmentName} ({formatLitres(p.requestedLitres)})</span>
            <span><strong>{formatCurrency(p.calculatedCost)}</strong> <span style={{ color: 'var(--success)' }}>(saves {formatCurrency(p.estimatedSavings)})</span></span>
          </div>
        ))}
      </div>

      <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', display: 'flex', justifyContent: 'space-between' }}>
        <span>Delivery: {formatDateTime(order.scheduledDeliveryTime)}</span>
        <span>Expires: {formatDateTime(order.expiresAt)}</span>
      </div>

      <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
        {order.status === 'OPEN' && !isMember && onJoin && (
          <button type="button" className="btn btn-primary btn-sm" onClick={() => onJoin(order)}>
            Join Shared Order
          </button>
        )}
        {order.status === 'OPEN' && isMember && onLeave && (
          <button type="button" className="btn btn-secondary btn-sm" onClick={() => onLeave(order)}>
            Leave Order
          </button>
        )}
        {order.status === 'OPEN' && isInitiator && onConfirm && (
          <button type="button" className="btn btn-success btn-sm" onClick={() => onConfirm(order)}>
            Confirm & Assign Tanker
          </button>
        )}
      </div>
    </div>
  );
}
