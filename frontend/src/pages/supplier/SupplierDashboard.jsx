import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { AlertTriangle, CheckCircle2, IndianRupee, Star, Truck, UserCheck } from 'lucide-react';
import { supplierApi } from '../../services/aquashareService';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import DataTable from '../../components/common/DataTable';
import { formatCurrency, formatLitres, getErrorMessage } from '../../utils/formatters';

export default function SupplierDashboard() {
  const [data, setData] = useState(null);
  const [recentBookings, setRecentBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [dash, bPage] = await Promise.all([
        supplierApi.getDashboard(),
        supplierApi.getBookings({ size: 8 }),
      ]);
      setData(dash);
      setRecentBookings(bPage.content || []);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  if (loading || (!data && !error)) return <LoadingSpinner label="Loading supplier operations..." />;
  if (error) return <ErrorMessage message={error} onRetry={load} />;

  return (
    <div>
      <div className="page-header">
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', flexWrap: 'wrap' }}>
            <h1 className="page-title">{data.supplier.businessName}</h1>
            <span className={`badge ${data.supplier.approvalStatus === 'APPROVED' ? 'badge-success' : 'badge-warning'}`}>
              {data.supplier.approvalStatus}
            </span>
          </div>
          <p className="page-subtitle">
            License: {data.supplier.licenseNumber} · Service Areas: {data.supplier.serviceAreas}
          </p>
        </div>
        <div style={{ display: 'flex', gap: '0.55rem', flexWrap: 'wrap' }}>
          <Link to="/supplier/tankers" className="btn btn-secondary">Manage Fleet</Link>
          <Link to="/supplier/requests" className="btn btn-primary">Incoming Requests ({data.pendingRequests})</Link>
        </div>
      </div>

      <div className="grid grid-4" style={{ marginBottom: '1.25rem' }}>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Fleet Availability</span>
            <span className="kpi-icon blue"><Truck size={18} /></span>
          </div>
          <div className="stat-value">{data.availableTankers} / {data.totalTankers}</div>
          <div className="stat-foot">Operational tankers ready</div>
        </div>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Pending & Emergency</span>
            <span className="kpi-icon red"><AlertTriangle size={18} /></span>
          </div>
          <div className="stat-value">{data.pendingRequests}</div>
          <div className="stat-foot" style={{ color: 'var(--critical)' }}>{data.emergencyRequests} emergency priority</div>
        </div>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Active / Completed</span>
            <span className="kpi-icon teal"><CheckCircle2 size={18} /></span>
          </div>
          <div className="stat-value">{data.activeBookings} / {data.completedDeliveries}</div>
          <div className="stat-foot">{data.cancelledBookings} cancelled/rejected</div>
        </div>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Recorded Revenue</span>
            <span className="kpi-icon green"><IndianRupee size={18} /></span>
          </div>
          <div className="stat-value" style={{ color: 'var(--success)' }}>{formatCurrency(data.totalRevenue)}</div>
          <div className="stat-foot"><Star size={12} color="#F59E0B" style={{ verticalAlign: 'middle' }} /> {data.averageRating} avg rating ({data.supplier.totalRatings} reviews)</div>
        </div>
      </div>

      <div className="card" style={{ marginBottom: '1.25rem' }}>
        <div className="card-title">Fleet Quick Actions</div>
        <div className="quick-actions-grid">
          <Link to="/supplier/requests" className="quick-action-tile"><AlertTriangle size={17} color="var(--warning)" /> Review Requests</Link>
          <Link to="/supplier/deliveries" className="quick-action-tile"><Truck size={17} color="var(--primary)" /> Active Deliveries</Link>
          <Link to="/supplier/tankers" className="quick-action-tile"><Truck size={17} color="var(--accent)" /> Add / Edit Tankers</Link>
          <Link to="/supplier/drivers" className="quick-action-tile"><UserCheck size={17} color="var(--primary)" /> Manage Drivers</Link>
        </div>
      </div>

      <div className="card">
        <div className="card-title">
          <span>Priority Booking Queue</span>
          <Link to="/supplier/requests" style={{ fontSize: '0.84rem' }}>Manage Queue →</Link>
        </div>
        <DataTable
          data={recentBookings}
          pageSize={5}
          columns={[
            { header: 'Booking', accessor: 'bookingCode' },
            { header: 'Apartment', accessor: 'apartmentName' },
            { header: 'Quantity', render: (b) => formatLitres(b.requestedQuantityLitres), accessor: 'requestedQuantityLitres' },
            { header: 'Price', render: (b) => formatCurrency(b.totalPrice), accessor: 'totalPrice' },
            { header: 'Priority', render: (b) => <span className={`badge ${b.priority === 'EMERGENCY' ? 'badge-critical' : 'badge-muted'}`}>{b.priority} ({b.priorityScore})</span>, accessor: 'priorityScore' },
            { header: 'Status', render: (b) => <span className="badge badge-info">{b.status}</span>, accessor: 'status' },
          ]}
        />
      </div>
    </div>
  );
}
