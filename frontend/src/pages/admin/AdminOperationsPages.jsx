import { useEffect, useState } from 'react';
import { adminApi, analyticsApi, apartmentApi, bookingApi, complaintApi } from '../../services/aquashareService';
import DataTable from '../../components/common/DataTable';
import AnalyticsChart from '../../components/charts/AnalyticsChart';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatDateTime, formatLitres } from '../../utils/formatters';

export function AdminApartmentsPage() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);
  useEffect(() => { apartmentApi.getMyApartments().then(setList).finally(() => setLoading(false)); }, []);
  if (loading) return <LoadingSpinner />;
  return (
    <div>
      <div className="page-header"><div><h1 className="page-title">All Apartments</h1></div></div>
      <div className="card">
        <DataTable data={list} columns={[
          { header: 'Name', accessor: 'name' },
          { header: 'Address', accessor: 'address' },
          { header: 'Blocks / Flats', render: (a) => `${a.totalBlocks} / ${a.totalFlats}`, accessor: 'totalFlats' },
          { header: 'Residents', accessor: 'residentCount' },
          { header: 'Manager', accessor: 'managerName' },
        ]} />
      </div>
    </div>
  );
}

export function AdminBookingsPage() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);
  useEffect(() => { bookingApi.getBookings({ size: 100 }).then((p) => setList(p.content || [])).finally(() => setLoading(false)); }, []);
  if (loading) return <LoadingSpinner />;
  return (
    <div>
      <div className="page-header"><div><h1 className="page-title">Platform Bookings</h1></div></div>
      <div className="card">
        <DataTable data={list} columns={[
          { header: 'Code', accessor: 'bookingCode' },
          { header: 'Apartment', accessor: 'apartmentName' },
          { header: 'Supplier', accessor: 'supplierName' },
          { header: 'Qty', render: (b) => formatLitres(b.requestedQuantityLitres), accessor: 'requestedQuantityLitres' },
          { header: 'Price', render: (b) => formatCurrency(b.totalPrice), accessor: 'totalPrice' },
          { header: 'Priority', render: (b) => <span className={`badge ${b.priority === 'EMERGENCY' ? 'badge-critical' : 'badge-muted'}`}>{b.priority} ({b.priorityScore})</span>, accessor: 'priority' },
          { header: 'Status', render: (b) => <span className="badge badge-info">{b.status}</span>, accessor: 'status' },
        ]} />
      </div>
    </div>
  );
}

export function AdminComplaintsPage() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);
  useEffect(() => { complaintApi.getAll({ size: 100 }).then((p) => setList(p.content || [])).finally(() => setLoading(false)); }, []);
  if (loading) return <LoadingSpinner />;
  return (
    <div>
      <div className="page-header"><div><h1 className="page-title">Reported Complaints</h1></div></div>
      <div className="card">
        <DataTable data={list} columns={[
          { header: 'Apartment', accessor: 'apartmentName' },
          { header: 'Resident', accessor: 'submittedByName' },
          { header: 'Category', accessor: 'category' },
          { header: 'Title', accessor: 'title' },
          { header: 'Status', render: (c) => <span className="badge badge-warning">{c.status}</span>, accessor: 'status' },
          { header: 'Date', accessor: (c) => formatDateTime(c.createdAt) },
        ]} />
      </div>
    </div>
  );
}

export function AdminReportsPage() {
  const [consumption, setConsumption] = useState(null);
  const [perf, setPerf] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([analyticsApi.getConsumption(), analyticsApi.getSupplierPerformance()])
      .then(([c, p]) => { setConsumption(c); setPerf(p); })
      .finally(() => setLoading(false));
  }, []);

  const handleExportCsv = async () => {
    const blob = await analyticsApi.exportCsv();
    const url = window.URL.createObjectURL(new Blob([blob]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', 'aquashare-platform-expenses.csv');
    document.body.appendChild(link);
    link.click();
    link.remove();
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Platform Analytics & Reports</h1>
          <p className="page-subtitle">Aggregated consumption and supplier performance across Hyderabad</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={handleExportCsv}>
          Export Platform CSV
        </button>
      </div>
      <div className="grid grid-2" style={{ marginBottom: '1.25rem' }}>
        <AnalyticsChart title="Platform Daily Water Consumption" type="line" data={consumption?.dailySeries || []} xKey="date" yKey="litres" />
        <AnalyticsChart title="Supplier Revenue Comparison" type="bar" data={perf} xKey="businessName" yKey="totalRevenue" />
      </div>
      <div className="card">
        <DataTable data={perf} columns={[
          { header: 'Supplier', accessor: 'businessName' },
          { header: 'Rating', accessor: 'rating' },
          { header: 'Total Bookings', accessor: 'totalBookings' },
          { header: 'Completed', accessor: 'completedDeliveries' },
          { header: 'Avg ETA (mins)', accessor: 'avgDeliveryMinutes' },
          { header: 'Revenue', render: (s) => formatCurrency(s.totalRevenue), accessor: 'totalRevenue' },
        ]} />
      </div>
    </div>
  );
}

export function AdminAuditLogsPage() {
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(true);
  useEffect(() => { adminApi.getAuditLogs(0, 100).then((p) => setLogs(p.content || [])).finally(() => setLoading(false)); }, []);
  if (loading) return <LoadingSpinner />;
  return (
    <div>
      <div className="page-header"><div><h1 className="page-title">Security Audit Logs</h1></div></div>
      <div className="card">
        <DataTable data={logs} columns={[
          { header: 'Actor', accessor: 'actorEmail' },
          { header: 'Action', render: (l) => <span className="badge badge-info">{l.action}</span>, accessor: 'action' },
          { header: 'Entity', render: (l) => `${l.entityType}#${l.entityId}`, accessor: 'entityType' },
          { header: 'Details', accessor: 'details' },
          { header: 'Timestamp', accessor: (l) => formatDateTime(l.createdAt) },
        ]} />
      </div>
    </div>
  );
}
