import { MapPin, Star, Truck } from 'lucide-react';
import { formatCurrency, formatLitres } from '../../utils/formatters';

export default function SupplierCard({ rec, onSelect, selected }) {
  return (
    <div
      className="card"
      style={{
        borderColor: selected ? 'var(--primary)' : 'var(--border)',
        borderWidth: selected ? '2px' : '1px',
        display: 'flex',
        flexDirection: 'column',
        gap: '0.65rem',
      }}
    >
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '0.5rem' }}>
        <div>
          <div style={{ fontWeight: 700, fontSize: '1rem' }}>{rec.businessName}</div>
          <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
            <Truck size={13} style={{ verticalAlign: 'middle' }} /> {rec.tankerRegistration} · {formatLitres(rec.capacityLitres)}
          </div>
        </div>
        <span className="badge badge-info">Score {rec.allocationScore}</span>
      </div>

      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.85rem', fontSize: '0.84rem', color: 'var(--text-muted)' }}>
        <span><MapPin size={13} style={{ verticalAlign: 'middle' }} /> {rec.distanceKm} km</span>
        <span>ETA ~{rec.estimatedDeliveryMinutes} mins</span>
        <span><Star size={13} color="#F59E0B" style={{ verticalAlign: 'middle' }} /> {rec.rating}</span>
      </div>

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '0.35rem' }}>
        <div style={{ fontWeight: 700, fontSize: '1.1rem', color: 'var(--primary)' }}>
          {formatCurrency(rec.tripPrice)}
        </div>
        {onSelect && (
          <button type="button" className="btn btn-primary btn-sm" onClick={() => onSelect(rec)}>
            {selected ? 'Selected' : 'Select & Book'}
          </button>
        )}
      </div>
    </div>
  );
}
