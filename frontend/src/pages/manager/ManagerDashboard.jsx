import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Activity, AlertTriangle, BarChart3, Droplets, IndianRupee, Share2, Truck, Users } from 'lucide-react';
import { analyticsApi, apartmentApi, bookingApi } from '../../services/aquashareService';
import { useManagerApartment } from './useManagerApartment';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ErrorMessage from '../../components/common/ErrorMessage';
import ShortageAlert from '../../components/common/ShortageAlert';
import PredictionCard from '../../components/common/PredictionCard';
import WaterLevelCard from '../../components/common/WaterLevelCard';
import AnalyticsChart from '../../components/charts/AnalyticsChart';
import { formatCurrency, formatHours, formatLitres, getErrorMessage, getRiskBadgeClass } from '../../utils/formatters';

export default function ManagerDashboard() {
  const { apartments, selectedApartment, setSelectedApartment, loading: aptLoading, error: aptError } = useManagerApartment();
  const [dashboard, setDashboard] = useState(null);
  const [consumption, setConsumption] = useState(null);
  const [recentBookings, setRecentBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadDashboard = useCallback(async () => {
    if (!selectedApartment) {
      setLoading(false);
      return;
    }
    setLoading(true);
    setError('');
    try {
      const [dash, cons, bPage] = await Promise.all([
        apartmentApi.getDashboard(selectedApartment.id),
        analyticsApi.getConsumption({ apartmentId: selectedApartment.id }),
        bookingApi.getBookings({ apartmentId: selectedApartment.id, size: 5 }),
      ]);
      setDashboard(dash);
      setConsumption(cons);
      setRecentBookings(bPage.content || []);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [selectedApartment]);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  if (aptLoading || loading || (selectedApartment && !dashboard && !error)) {
    return <LoadingSpinner label="Loading apartment command center..." />;
  }
  if (aptError || error) return <ErrorMessage message={aptError || error} onRetry={loadDashboard} />;

  if (!selectedApartment) {
    return (
      <div className="card" style={{ textAlign: 'center', padding: '3rem' }}>
        <h2>No Apartment Configured Yet</h2>
        <p style={{ color: 'var(--text-muted)', margin: '0.6rem 0 1.25rem' }}>
          Register your residential apartment and configure water tanks to start shortage monitoring.
        </p>
        <Link to="/manager/apartments" className="btn btn-primary">Setup Apartment</Link>
      </div>
    );
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', flexWrap: 'wrap' }}>
            <h1 className="page-title">{dashboard.apartment.name}</h1>
            <span className={`badge ${getRiskBadgeClass(dashboard.riskLevel)}`}>{dashboard.riskLevel} RISK</span>
          </div>
          <p className="page-subtitle">
            {dashboard.apartment.address} · {dashboard.apartment.totalBlocks} Blocks · {dashboard.apartment.totalFlats} Flats · {dashboard.apartment.residentCount} Residents
          </p>
        </div>
        <div style={{ display: 'flex', gap: '0.6rem', flexWrap: 'wrap', alignItems: 'center' }}>
          {apartments.length > 1 && (
            <select
              style={{ width: 'auto', minWidth: 200 }}
              value={selectedApartment.id}
              onChange={(e) => setSelectedApartment(apartments.find((a) => String(a.id) === e.target.value))}
            >
              {apartments.map((a) => <option key={a.id} value={a.id}>{a.name}</option>)}
            </select>
          )}
          <Link to="/manager/tanks" className="btn btn-secondary">Log Reading</Link>
          <Link to="/manager/book-tanker" className="btn btn-primary">Book Tanker</Link>
        </div>
      </div>

      <ShortageAlert prediction={dashboard.latestPrediction} />

      <div className="grid grid-4" style={{ marginBottom: '1.25rem' }}>
        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Available Water ({dashboard.fillPercentage}%)</span>
            <span className="kpi-icon blue"><Droplets size={18} /></span>
          </div>
          <div className="stat-value" style={{ color: 'var(--primary)' }}>{formatLitres(dashboard.currentWaterLitres)}</div>
          <div className="stat-foot">of {formatLitres(dashboard.totalTankCapacityLitres)} total capacity</div>
        </div>

        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Consumed Today</span>
            <span className="kpi-icon cyan"><Activity size={18} /></span>
          </div>
          <div className="stat-value">{formatLitres(dashboard.waterConsumedTodayLitres)}</div>
          <div className="stat-foot">Avg {formatLitres(dashboard.avgHourlyConsumptionLitres)}/hr · {formatHours(dashboard.estimatedHoursRemaining)} left</div>
        </div>

        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Active Tanker Bookings</span>
            <span className="kpi-icon amber"><Truck size={18} /></span>
          </div>
          <div className="stat-value">{dashboard.activeBookingsCount}</div>
          <div className="stat-foot">Registered residents: {dashboard.registeredResidentsCount}</div>
        </div>

        <div className="card kpi-card">
          <div className="kpi-top">
            <span className="stat-label">Monthly Water Spend</span>
            <span className="kpi-icon green"><IndianRupee size={18} /></span>
          </div>
          <div className="stat-value">{formatCurrency(dashboard.monthlyExpenditure)}</div>
          <div className="stat-foot">Tracked across tankers & municipal bills</div>
        </div>
      </div>

      <div className="card" style={{ marginBottom: '1.25rem' }}>
        <div className="card-title">Quick Operations</div>
        <div className="quick-actions-grid">
          <Link to="/manager/tanks" className="quick-action-tile"><Droplets size={17} color="var(--primary)" /> Update Tank Reading</Link>
          <Link to="/manager/emergency-booking" className="quick-action-tile"><AlertTriangle size={17} color="var(--critical)" /> Emergency Tanker</Link>
          <Link to="/manager/shared-orders" className="quick-action-tile"><Share2 size={17} color="var(--accent)" /> Shared Tanker Pool</Link>
          <Link to="/manager/track-delivery" className="quick-action-tile"><Truck size={17} color="var(--primary)" /> Track & Verify OTP</Link>
          <Link to="/manager/residents" className="quick-action-tile"><Users size={17} color="var(--primary)" /> Invite Residents</Link>
          <Link to="/manager/analytics" className="quick-action-tile"><BarChart3 size={17} color="var(--accent)" /> Analytics & CSV</Link>
        </div>
      </div>

      <div style={{ marginBottom: '1.25rem' }}>
        <PredictionCard prediction={dashboard.latestPrediction} />
      </div>

      <div className="grid grid-2" style={{ marginBottom: '1.25rem', alignItems: 'start' }}>
        <AnalyticsChart
          title="Recent Daily Consumption Trend (Litres)"
          type="bar"
          data={consumption?.dailySeries || []}
          xKey="date"
          yKey="litres"
        />

        <div className="card">
          <div className="card-title">
            <span>Recent Tanker Bookings</span>
            <Link to="/manager/track-delivery" style={{ fontSize: '0.84rem' }}>View All →</Link>
          </div>
          {recentBookings.length === 0 ? (
            <div style={{ color: 'var(--text-muted)', padding: '2rem 0', textAlign: 'center', fontSize: '0.88rem' }}>
              No bookings placed yet. Use Smart Allocation to book your first tanker.
            </div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Code</th><th>Supplier</th><th>Qty</th><th>Status</th></tr>
                </thead>
                <tbody>
                  {recentBookings.map((b) => (
                    <tr key={b.id}>
                      <td><strong>{b.bookingCode}</strong></td>
                      <td>{b.supplierName}</td>
                      <td>{formatLitres(b.requestedQuantityLitres)}</td>
                      <td><span className={`badge ${b.status === 'DELIVERED' ? 'badge-success' : b.priority === 'EMERGENCY' ? 'badge-critical' : 'badge-info'}`}>{b.status}</span></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      <div className="card-title" style={{ marginBottom: '0.75rem' }}>
        <span>Water Tank Inventory ({dashboard.tanks?.length || 0})</span>
        <Link to="/manager/tanks" style={{ fontSize: '0.85rem' }}>Manage Tanks →</Link>
      </div>
      <div className="grid grid-3">
        {(dashboard.tanks || []).map((tank) => (
          <WaterLevelCard key={tank.id} tank={tank} />
        ))}
      </div>
    </div>
  );
}
