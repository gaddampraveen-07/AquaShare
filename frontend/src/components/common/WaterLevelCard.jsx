import { Wrench } from 'lucide-react';
import WaterTankGauge from './WaterTankGauge';
import { formatDateTime, formatLitres } from '../../utils/formatters';

export default function WaterLevelCard({ tank, onRecordReading, onToggleMaintenance }) {
  return (
    <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.9rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <span className="badge badge-info">{tank.tankType}</span>
        {tank.underMaintenance ? (
          <span className="badge badge-warning"><Wrench size={12} /> Maintenance</span>
        ) : (
          <span className="badge badge-success">Active</span>
        )}
      </div>

      <WaterTankGauge
        percentage={tank.percentageFull}
        name={tank.tankName}
        currentLitres={tank.currentLevelLitres}
        capacityLitres={tank.capacityLitres}
      />

      <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)', display: 'flex', justifyContent: 'space-between' }}>
        <span>Min Threshold: {formatLitres(tank.minThresholdLitres)}</span>
        <span>Updated: {formatDateTime(tank.lastReadingAt)}</span>
      </div>

      {(onRecordReading || onToggleMaintenance) && (
        <div style={{ display: 'flex', gap: '0.5rem', marginTop: 'auto' }}>
          {onRecordReading && (
            <button type="button" className="btn btn-primary btn-sm" onClick={() => onRecordReading(tank)}>
              Update Reading
            </button>
          )}
          {onToggleMaintenance && (
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => onToggleMaintenance(tank)}>
              {tank.underMaintenance ? 'End Maintenance' : 'Maintenance'}
            </button>
          )}
        </div>
      )}
    </div>
  );
}
