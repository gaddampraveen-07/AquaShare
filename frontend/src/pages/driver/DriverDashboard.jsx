import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle2, MapPin, Navigation, ShieldCheck, Truck } from 'lucide-react';
import { driverApi } from '../../services/aquashareService';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import BookingCard from '../../components/common/BookingCard';
import { getErrorMessage } from '../../utils/formatters';

export default function DriverDashboard() {
  const [deliveries, setDeliveries] = useState([]);
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [p, d] = await Promise.all([driverApi.getProfile(), driverApi.getDeliveries()]);
      setProfile(p);
      setDeliveries(d);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  if (loading || (!profile && !error)) return <LoadingSpinner label="Loading driver dispatch..." />;
  if (error) return <ErrorMessage message={error} onRetry={load} />;

  const active = deliveries.filter((d) => !['DELIVERED', 'CANCELLED', 'REJECTED', 'DELIVERY_FAILED'].includes(d.status));
  const completed = deliveries.filter((d) => d.status === 'DELIVERED');

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Driver Dispatch Console</h1>
          <p className="page-subtitle">
            Assigned Vehicle: <strong>{profile?.vehicleRegistration || 'Unassigned'}</strong> · License: {profile?.licenseNumber}
          </p>
        </div>
        <div style={{ display: 'flex', gap: '0.55rem' }}>
          <Link to="/driver/active" className="btn btn-primary"><Navigation size={16} /> Active Delivery</Link>
          <Link to="/driver/verify" className="btn btn-secondary"><ShieldCheck size={16} /> OTP Verify</Link>
        </div>
      </div>

      <div className="grid grid-3" style={{ marginBottom: '1.25rem' }}>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Active Assigned Deliveries</span>
            <span className="kpi-icon blue"><Truck size={18} /></span>
          </div>
          <div className="stat-value" style={{ color: 'var(--primary)' }}>{active.length}</div>
          <div className="stat-foot">Ready for dispatch or in transit</div>
        </div>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Completed Deliveries</span>
            <span className="kpi-icon green"><CheckCircle2 size={18} /></span>
          </div>
          <div className="stat-value" style={{ color: 'var(--success)' }}>{completed.length}</div>
          <div className="stat-foot">OTP-verified trips</div>
        </div>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Location Telemetry</span>
            <span className="kpi-icon teal"><MapPin size={18} /></span>
          </div>
          <div className="stat-value" style={{ fontSize: '1.25rem' }}>{profile?.locationSource || 'SIMULATED'}</div>
          <div className="stat-foot">Share live GPS from Active Delivery</div>
        </div>
      </div>

      <div className="card-title">Assigned Delivery Queue</div>
      {active.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)', padding: '2.5rem' }}>
          No active deliveries assigned right now.
        </div>
      ) : (
        <div className="grid grid-2">
          {active.map((b) => (
            <BookingCard
              key={b.id}
              booking={b}
              actions={<Link to="/driver/active" className="btn btn-sm btn-primary">Open Delivery</Link>}
            />
          ))}
        </div>
      )}
    </div>
  );
}
