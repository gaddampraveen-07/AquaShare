import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { adminApi } from '../../services/aquashareService';
import DataTable from '../../components/common/DataTable';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { getErrorMessage } from '../../utils/formatters';

export default function AdminSuppliersPage() {
  const [suppliers, setSuppliers] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      setSuppliers(await adminApi.getSuppliers());
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  const handleAction = async (id, approve) => {
    try {
      if (approve) await adminApi.approveSupplier(id, 'Verified by Admin');
      else await adminApi.rejectSupplier(id, 'License verification failed');
      toast.success(`Supplier ${approve ? 'approved' : 'rejected'}`);
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Supplier Verification</h1>
          <p className="page-subtitle">Approve or reject water tanker supplier registrations</p>
        </div>
      </div>
      <div className="card">
        <DataTable
          data={suppliers}
          columns={[
            { header: 'Business Name', accessor: 'businessName' },
            { header: 'License No.', accessor: 'licenseNumber' },
            { header: 'Service Areas', accessor: 'serviceAreas' },
            { header: 'Tankers', render: (s) => s.tankers?.length || 0, accessor: (s) => s.tankers?.length || 0 },
            { header: 'Rating', accessor: 'rating' },
            { header: 'Status', render: (s) => <span className={`badge ${s.approvalStatus === 'APPROVED' ? 'badge-success' : s.approvalStatus === 'PENDING' ? 'badge-warning' : 'badge-danger'}`}>{s.approvalStatus}</span>, accessor: 'approvalStatus' },
            {
              header: 'Actions',
              render: (s) => (
                <div style={{ display: 'flex', gap: '0.4rem' }}>
                  {s.approvalStatus !== 'APPROVED' && (
                    <button type="button" className="btn btn-sm btn-success" onClick={() => handleAction(s.id, true)}>Approve</button>
                  )}
                  {s.approvalStatus !== 'REJECTED' && (
                    <button type="button" className="btn btn-sm btn-danger" onClick={() => handleAction(s.id, false)}>Reject</button>
                  )}
                </div>
              ),
              accessor: 'id',
            },
          ]}
        />
      </div>
    </div>
  );
}
