import { Clock, Droplets, Info } from 'lucide-react';
import { formatDateTime, formatHours, formatLitres, getRiskBadgeClass } from '../../utils/formatters';

export default function PredictionCard({ prediction }) {
  if (!prediction) return null;
  return (
    <div className="card">
      <div className="card-title">
        <span style={{ display: 'flex', alignItems: 'center', gap: '0.45rem' }}>
          <Clock size={17} color="var(--primary)" /> Water Shortage Prediction
        </span>
        <span className={`badge ${getRiskBadgeClass(prediction.riskLevel)}`}>{prediction.riskLevel}</span>
      </div>

      <div className="grid grid-4" style={{ marginTop: '0.75rem' }}>
        <div>
          <div className="stat-label">Remaining Water</div>
          <div style={{ fontWeight: 700, fontSize: '1.15rem' }}>{formatLitres(prediction.remainingWaterLitres)}</div>
        </div>
        <div>
          <div className="stat-label">Avg Hourly Consumption</div>
          <div style={{ fontWeight: 700, fontSize: '1.15rem' }}>{formatLitres(prediction.avgHourlyConsumption)}/hr</div>
        </div>
        <div>
          <div className="stat-label">Est. Time Remaining</div>
          <div style={{ fontWeight: 700, fontSize: '1.15rem' }}>{formatHours(prediction.estimatedHoursRemaining)}</div>
        </div>
        <div>
          <div className="stat-label">Recommended Tanker</div>
          <div style={{ fontWeight: 700, fontSize: '1.15rem', color: 'var(--primary)' }}>
            <Droplets size={15} style={{ verticalAlign: 'middle' }} /> {formatLitres(prediction.recommendedTankerLitres)}
          </div>
        </div>
      </div>

      <div style={{ marginTop: '0.9rem', paddingTop: '0.75rem', borderTop: '1px solid var(--border)', fontSize: '0.82rem', color: 'var(--text-muted)', display: 'flex', flexWrap: 'wrap', gap: '1rem', justifyContent: 'space-between' }}>
        <span>Depletion Est.: {formatDateTime(prediction.estimatedDepletionTime)}</span>
        <span>Recommend Book By: {formatDateTime(prediction.recommendedBookingTime)}</span>
        <span>Confidence: <strong>{prediction.confidenceIndicator}</strong></span>
      </div>
      <div style={{ marginTop: '0.5rem', fontSize: '0.78rem', color: 'var(--text-muted)', display: 'flex', alignItems: 'center', gap: '0.35rem' }}>
        <Info size={13} /> {prediction.estimateDisclaimer}
      </div>
    </div>
  );
}
