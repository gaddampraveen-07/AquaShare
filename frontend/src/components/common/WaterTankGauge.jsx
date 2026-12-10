export default function WaterTankGauge({ percentage = 0, name, currentLitres, capacityLitres }) {
  const clamped = Math.max(0, Math.min(100, Number(percentage || 0)));
  const statusClass = clamped <= 20 ? 'critical' : clamped <= 40 ? 'warning' : '';

  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
      <div className="tank-visual" aria-label={`${name || 'Water tank'} ${clamped.toFixed(0)}% full`}>
        <div className={`tank-water ${statusClass}`} style={{ height: `${clamped}%` }}>
          <div className="tank-wave" />
        </div>
        <div className="tank-pct-label">{clamped.toFixed(0)}%</div>
      </div>
      <div>
        {name && <div style={{ fontWeight: 700, fontSize: '0.98rem' }}>{name}</div>}
        <div style={{ fontSize: '0.88rem', color: 'var(--text-muted)', marginTop: 2 }}>
          {Number(currentLitres || 0).toLocaleString('en-IN')} / {Number(capacityLitres || 0).toLocaleString('en-IN')} L
        </div>
      </div>
    </div>
  );
}
