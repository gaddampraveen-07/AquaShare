import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Clock, Droplets, IndianRupee, Megaphone, MessageSquareWarning, Truck } from 'lucide-react';
import { residentApi } from '../../services/aquashareService';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import ShortageAlert from '../../components/common/ShortageAlert';
import WaterTankGauge from '../../components/common/WaterTankGauge';
import { formatCurrency, formatDateTime, formatHours, formatLitres, getErrorMessage, getRiskBadgeClass } from '../../utils/formatters';

export default function ResidentDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      setData(await residentApi.getDashboard());
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  if (loading || (!data && !error)) return <LoadingSpinner label="Loading community water status..." />;
  if (error) return <ErrorMessage message={error} onRetry={load} />;

  const ws = data.waterSummary;

  return (
    <div>
      <div className="page-header">
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', flexWrap: 'wrap' }}>
            <h1 className="page-title">{data.apartmentName} — Flat {data.flatNumber}</h1>
            <span className={`badge ${getRiskBadgeClass(ws.riskLevel)}`}>{ws.riskLevel}</span>
          </div>
          <p className="page-subtitle">Community water availability, tanker delivery updates, and monthly charges</p>
        </div>
        <Link to="/resident/report-issue" className="btn btn-primary">
          <MessageSquareWarning size={16} /> Report Leakage / Issue
        </Link>
      </div>

      <ShortageAlert prediction={ws.latestPrediction} showBookButton={false} />

      <div className="grid grid-4" style={{ marginBottom: '1.25rem' }}>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Community Reserve</span>
            <span className="kpi-icon blue"><Droplets size={18} /></span>
          </div>
          <div className="stat-value" style={{ color: 'var(--primary)' }}>{formatLitres(ws.currentWaterLitres)}</div>
          <div className="stat-foot">{ws.fillPercentage}% of {formatLitres(ws.totalTankCapacityLitres)}</div>
        </div>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Estimated Time Left</span>
            <span className="kpi-icon amber"><Clock size={18} /></span>
          </div>
          <div className="stat-value">{formatHours(ws.estimatedHoursRemaining)}</div>
          <div className="stat-foot">Avg usage: {formatLitres(ws.avgHourlyConsumptionLitres)}/hr</div>
        </div>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Upcoming Tankers</span>
            <span className="kpi-icon cyan"><Truck size={18} /></span>
          </div>
          <div className="stat-value">{data.upcomingDeliveries?.length || 0}</div>
          <div className="stat-foot"><Link to="/resident/deliveries">View delivery schedule →</Link></div>
        </div>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Monthly Water Charge</span>
            <span className="kpi-icon green"><IndianRupee size={18} /></span>
          </div>
          <div className="stat-value">{formatCurrency(data.monthlyWaterChargePerFlat)}</div>
          <div className="stat-foot">Published by apartment manager</div>
        </div>
      </div>

      <div className="grid grid-2" style={{ marginBottom: '1.25rem', alignItems: 'start' }}>
        <div className="card">
          <div className="card-title">
            <span>Community Tank Levels</span>
            <Link to="/resident/water" style={{ fontSize: '0.84rem' }}>Details →</Link>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1.15rem' }}>
            {(ws.tanks || []).map((t) => (
              <WaterTankGauge key={t.id} percentage={t.percentageFull} name={t.tankName} currentLitres={t.currentLevelLitres} capacityLitres={t.capacityLitres} />
            ))}
          </div>
        </div>

        <div className="card">
          <div className="card-title"><span><Megaphone size={16} style={{ verticalAlign: 'middle' }} /> Announcements & Conservation</span></div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.65rem', marginBottom: '1rem' }}>
            {(data.announcements || []).map((a) => (
              <div key={a.id} style={{ padding: '0.75rem', background: 'var(--surface-alt)', borderRadius: 9, borderLeft: '3px solid var(--primary)' }}>
                <div style={{ fontWeight: 600, fontSize: '0.9rem' }}>{a.title}</div>
                <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)', marginTop: 2 }}>{a.content}</div>
                <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: 4 }}>{formatDateTime(a.createdAt)}</div>
              </div>
            ))}
          </div>
          <div style={{ fontWeight: 700, fontSize: '0.86rem', marginBottom: '0.4rem' }}>Daily Water Conservation Tips</div>
          <ul style={{ paddingLeft: '1.1rem', fontSize: '0.84rem', color: 'var(--text-muted)', display: 'flex', flexDirection: 'column', gap: '0.25rem' }}>
            {(data.conservationTips || []).map((tip, i) => <li key={i}>{tip}</li>)}
          </ul>
        </div>
      </div>
    </div>
  );
}
