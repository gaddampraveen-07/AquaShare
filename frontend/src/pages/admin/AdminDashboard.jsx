import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Building2, CheckCircle2, IndianRupee, ShieldAlert, Truck, Users } from 'lucide-react';
import { adminApi, analyticsApi } from '../../services/aquashareService';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import AnalyticsChart from '../../components/charts/AnalyticsChart';
import { formatCurrency, getErrorMessage } from '../../utils/formatters';

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [consumption, setConsumption] = useState(null);
  const [perf, setPerf] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [s, c, p] = await Promise.all([
        adminApi.getDashboard(),
        analyticsApi.getConsumption(),
        analyticsApi.getSupplierPerformance(),
      ]);
      setStats(s);
      setConsumption(c);
      setPerf(p);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  if (loading || (!stats && !error)) return <LoadingSpinner label="Loading platform governance overview..." />;
  if (error) return <ErrorMessage message={error} onRetry={load} />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Platform Administration</h1>
          <p className="page-subtitle">Hyderabad water ecosystem health, supplier approvals, and algorithm governance</p>
        </div>
        <div style={{ display: 'flex', gap: '0.55rem', flexWrap: 'wrap' }}>
          <Link to="/admin/suppliers" className="btn btn-secondary">Supplier Approvals ({stats.pendingSuppliers})</Link>
          <Link to="/admin/settings" className="btn btn-primary">Algorithm Settings</Link>
        </div>
      </div>

      <div className="grid grid-4" style={{ marginBottom: '1.25rem' }}>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Registered Users</span>
            <span className="kpi-icon blue"><Users size={18} /></span>
          </div>
          <div className="stat-value">{stats.totalUsers}</div>
          <div className="stat-foot">{stats.totalApartments} active apartment communities</div>
        </div>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Suppliers & Fleet</span>
            <span className="kpi-icon teal"><Truck size={18} /></span>
          </div>
          <div className="stat-value">{stats.approvedSuppliers} / {stats.registeredTankers}</div>
          <div className="stat-foot">{stats.pendingSuppliers} pending verification</div>
        </div>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Active / Emergency</span>
            <span className="kpi-icon red"><ShieldAlert size={18} /></span>
          </div>
          <div className="stat-value">{stats.activeBookings} / <span style={{ color: 'var(--critical)' }}>{stats.emergencyRequests}</span></div>
          <div className="stat-foot"><CheckCircle2 size={12} color="var(--success)" /> {stats.completedDeliveries} completed deliveries</div>
        </div>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Platform Transactions</span>
            <span className="kpi-icon green"><IndianRupee size={18} /></span>
          </div>
          <div className="stat-value" style={{ color: 'var(--success)' }}>{formatCurrency(stats.totalPlatformTransactions)}</div>
          <div className="stat-foot"><Building2 size={12} /> Across all verified orders</div>
        </div>
      </div>

      <div className="grid grid-2">
        <AnalyticsChart
          title="Platform Daily Water Consumption (Litres)"
          type="line"
          data={consumption?.dailySeries || []}
          xKey="date"
          yKey="litres"
        />
        <AnalyticsChart
          title="Supplier Revenue Breakdown (₹)"
          type="bar"
          data={perf}
          xKey="businessName"
          yKey="totalRevenue"
        />
      </div>
    </div>
  );
}
