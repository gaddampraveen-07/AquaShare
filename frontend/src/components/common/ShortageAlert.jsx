import { AlertTriangle, ShieldAlert } from 'lucide-react';
import { Link } from 'react-router-dom';
import { formatHours, formatLitres } from '../../utils/formatters';

export default function ShortageAlert({ prediction, showBookButton = true }) {
  if (!prediction || prediction.riskLevel === 'NORMAL') return null;
  const isCritical = prediction.riskLevel === 'CRITICAL';
  const cls = isCritical ? 'alert-critical' : 'alert-warning';

  return (
    <div className={`alert-banner ${cls}`} role="alert">
      {isCritical ? <ShieldAlert size={22} style={{ flexShrink: 0, marginTop: 2 }} /> : <AlertTriangle size={22} style={{ flexShrink: 0, marginTop: 2 }} />}
      <div style={{ flex: 1 }}>
        <div style={{ fontWeight: 700, fontSize: '0.96rem' }}>
          {isCritical ? 'CRITICAL WATER SHORTAGE ALERT' : `WATER SHORTAGE WARNING (${prediction.riskLevel})`}
        </div>
        <div style={{ fontSize: '0.88rem', marginTop: 2 }}>
          Estimated {formatHours(prediction.estimatedHoursRemaining)} remaining ({formatLitres(prediction.remainingWaterLitres)} left at{' '}
          {formatLitres(prediction.avgHourlyConsumption)}/hr).
          {prediction.immediateBookingRecommended && ' Immediate tanker booking is recommended.'}
        </div>
      </div>
      {showBookButton && (
        <Link to="/manager/emergency-booking" className="btn btn-sm btn-danger" style={{ whiteSpace: 'nowrap' }}>
          Book Emergency Tanker
        </Link>
      )}
    </div>
  );
}
