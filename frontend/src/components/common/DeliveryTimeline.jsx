import { CheckCircle2 } from 'lucide-react';
import { formatDateTime } from '../../utils/formatters';

const LIFECYCLE = ['PENDING', 'ACCEPTED', 'DRIVER_ASSIGNED', 'DISPATCHED', 'IN_TRANSIT', 'ARRIVED', 'DELIVERED'];

export default function DeliveryTimeline({ currentStatus, history = [] }) {
  const currentIdx = LIFECYCLE.indexOf(currentStatus);

  return (
    <div className="timeline">
      {LIFECYCLE.map((step, idx) => {
        const done = currentIdx > idx || currentStatus === 'DELIVERED';
        const isCurrent = currentStatus === step && currentStatus !== 'DELIVERED';
        const entry = history.find((h) => h.newStatus === step);

        return (
          <div key={step} className="timeline-step">
            <div className={`timeline-dot ${done ? 'done' : isCurrent ? 'current' : ''}`} />
            <div style={{ flex: 1 }}>
              <div style={{ fontWeight: done || isCurrent ? 600 : 400, fontSize: '0.88rem', display: 'flex', alignItems: 'center', gap: '0.35rem' }}>
                {step.replace('_', ' ')}
                {done && <CheckCircle2 size={14} color="var(--success)" />}
              </div>
              {entry && (
                <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>
                  {formatDateTime(entry.changedAt)} {entry.remarks ? `· ${entry.remarks}` : ''}
                </div>
              )}
            </div>
          </div>
        );
      })}
    </div>
  );
}
