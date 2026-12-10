import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { Download } from 'lucide-react';
import { analyticsApi } from '../../services/aquashareService';
import { useManagerApartment } from './useManagerApartment';
import AnalyticsChart from '../../components/charts/AnalyticsChart';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatLitres, getErrorMessage } from '../../utils/formatters';

export default function AnalyticsPage() {
  const { selectedApartment, loading: aptLoading } = useManagerApartment();
  const [rangePreset, setRangePreset] = useState('30d');
  const [customStart, setCustomStart] = useState('');
  const [customEnd, setCustomEnd] = useState('');
  const [consumption, setConsumption] = useState(null);
  const [expenses, setExpenses] = useState(null);
  const [bookings, setBookings] = useState(null);
  const [loading, setLoading] = useState(true);

  const computeDates = useCallback(() => {
    const now = new Date();
    let start = new Date(now.getTime() - 30 * 86400 * 1000);
    if (rangePreset === 'today') {
      start = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    } else if (rangePreset === '7d') {
      start = new Date(now.getTime() - 7 * 86400 * 1000);
    } else if (rangePreset === 'month') {
      start = new Date(now.getFullYear(), now.getMonth(), 1);
    } else if (rangePreset === 'custom' && customStart && customEnd) {
      return { start: new Date(customStart).toISOString(), end: new Date(customEnd).toISOString() };
    }
    return { start: start.toISOString(), end: now.toISOString() };
  }, [rangePreset, customStart, customEnd]);

  const load = useCallback(async () => {
    if (!selectedApartment) { setLoading(false); return; }
    setLoading(true);
    try {
      const { start, end } = computeDates();
      const params = { apartmentId: selectedApartment.id, start, end };
      const [c, e, b] = await Promise.all([
        analyticsApi.getConsumption(params),
        analyticsApi.getExpenses(params),
        analyticsApi.getBookings(params),
      ]);
      setConsumption(c);
      setExpenses(e);
      setBookings(b);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [selectedApartment, computeDates]);

  useEffect(() => { load(); }, [load]);

  const handleExportCsv = async () => {
    try {
      const blob = await analyticsApi.exportCsv(selectedApartment.id);
      const url = window.URL.createObjectURL(new Blob([blob]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `aquashare-expenses-${selectedApartment.id}.csv`);
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (aptLoading || loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Water Analytics & Reports</h1>
          <p className="page-subtitle">Real-time database-backed analytics for consumption, expenditure, and tanker efficiency</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={handleExportCsv}>
          <Download size={16} /> Export CSV Report
        </button>
      </div>

      <div className="card" style={{ marginBottom: '1.25rem', display: 'flex', flexWrap: 'wrap', gap: '0.6rem', alignItems: 'center' }}>
        {[
          { id: 'today', label: 'Today' },
          { id: '7d', label: 'Last 7 Days' },
          { id: '30d', label: 'Last 30 Days' },
          { id: 'month', label: 'Current Month' },
          { id: 'custom', label: 'Custom Range' },
        ].map((p) => (
          <button
            key={p.id}
            type="button"
            className={`btn btn-sm ${rangePreset === p.id ? 'btn-primary' : 'btn-secondary'}`}
            onClick={() => setRangePreset(p.id)}
          >
            {p.label}
          </button>
        ))}
        {rangePreset === 'custom' && (
          <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
            <input type="date" value={customStart} onChange={(e) => setCustomStart(e.target.value)} style={{ width: 'auto' }} />
            <input type="date" value={customEnd} onChange={(e) => setCustomEnd(e.target.value)} style={{ width: 'auto' }} />
          </div>
        )}
      </div>

      <div className="grid grid-4" style={{ marginBottom: '1.25rem' }}>
        <div className="card">
          <div className="stat-label">Total Consumed</div>
          <div className="stat-value">{formatLitres(consumption?.totalConsumedLitres)}</div>
        </div>
        <div className="card">
          <div className="stat-label">Per Resident Usage</div>
          <div className="stat-value">{formatLitres(consumption?.consumptionPerResidentLitres)}</div>
        </div>
        <div className="card">
          <div className="stat-label">Total Expenditure</div>
          <div className="stat-value">{formatCurrency(expenses?.totalExpenditure)}</div>
        </div>
        <div className="card">
          <div className="stat-label">Shared Booking Savings</div>
          <div className="stat-value" style={{ color: 'var(--success)' }}>{formatCurrency(bookings?.sharedOrderSavings)}</div>
        </div>
      </div>

      <div className="grid grid-2" style={{ marginBottom: '1.25rem' }}>
        <AnalyticsChart title="Daily Water Consumption (Litres)" type="line" data={consumption?.dailySeries || []} xKey="date" yKey="litres" />
        <AnalyticsChart title="Monthly Water Expenditure (₹)" type="bar" data={expenses?.monthlySeries || []} xKey="month" yKey="amount" />
      </div>

      <div className="grid grid-2">
        <AnalyticsChart title="Water Source Distribution" type="pie" data={consumption?.sourceDistribution || []} nameKey="source" yKey="litres" />
        <AnalyticsChart title="Expenses by Category" type="pie" data={expenses?.byCategory || []} nameKey="category" yKey="amount" />
      </div>
    </div>
  );
}
