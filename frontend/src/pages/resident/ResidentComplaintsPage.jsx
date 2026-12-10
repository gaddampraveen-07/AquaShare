import { useEffect, useState } from 'react';
import { complaintApi } from '../../services/aquashareService';
import DataTable from '../../components/common/DataTable';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatDateTime } from '../../utils/formatters';

export default function ResidentComplaintsPage() {
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    complaintApi.getAll().then((p) => setComplaints(p.content || [])).finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">My Reported Issues</h1>
          <p className="page-subtitle">Track resolution progress on your water complaints</p>
        </div>
      </div>
      <div className="card">
        <DataTable
          data={complaints}
          columns={[
            { header: 'Category', render: (c) => <span className="badge badge-info">{c.category}</span>, accessor: 'category' },
            { header: 'Title', accessor: 'title' },
            { header: 'Status', render: (c) => <span className={`badge ${c.status === 'RESOLVED' ? 'badge-success' : 'badge-warning'}`}>{c.status}</span>, accessor: 'status' },
            { header: 'Resolution Notes', accessor: (c) => c.resolutionNotes || '—' },
            { header: 'Submitted', accessor: (c) => formatDateTime(c.createdAt) },
          ]}
        />
      </div>
    </div>
  );
}
