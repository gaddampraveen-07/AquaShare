import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { adminApi } from '../../services/aquashareService';
import DataTable from '../../components/common/DataTable';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { getErrorMessage } from '../../utils/formatters';

export default function AdminUsersPage() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const page = await adminApi.getUsers(0, 100);
      setUsers(page.content || []);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  const toggleActive = async (u) => {
    try {
      await adminApi.updateUserStatus(u.id, !u.active);
      toast.success(`User ${u.email} ${!u.active ? 'activated' : 'deactivated'}`);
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
          <h1 className="page-title">User Management</h1>
          <p className="page-subtitle">Manage platform accounts and activation status (secrets never exposed)</p>
        </div>
      </div>
      <div className="card">
        <DataTable
          data={users}
          columns={[
            { header: 'Name', accessor: 'fullName' },
            { header: 'Email', accessor: 'email' },
            { header: 'Mobile', accessor: 'mobileNumber' },
            { header: 'Roles', render: (u) => (u.roles || []).map((r) => <span key={r} className="badge badge-info" style={{ marginRight: 4 }}>{r}</span>), accessor: (u) => (u.roles || []).join(',') },
            { header: 'Status', render: (u) => <span className={`badge ${u.active ? 'badge-success' : 'badge-danger'}`}>{u.active ? 'Active' : 'Inactive'}</span>, accessor: 'active' },
            {
              header: 'Action',
              render: (u) => (
                <button type="button" className={`btn btn-sm ${u.active ? 'btn-danger' : 'btn-success'}`} onClick={() => toggleActive(u)}>
                  {u.active ? 'Deactivate' : 'Activate'}
                </button>
              ),
              accessor: 'id',
            },
          ]}
        />
      </div>
    </div>
  );
}
