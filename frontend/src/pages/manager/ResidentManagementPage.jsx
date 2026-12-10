import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { Copy, KeyRound } from 'lucide-react';
import { apartmentApi } from '../../services/aquashareService';
import { useManagerApartment } from './useManagerApartment';
import DataTable from '../../components/common/DataTable';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatDateTime, getErrorMessage } from '../../utils/formatters';

export default function ResidentManagementPage() {
  const { selectedApartment, loading: aptLoading } = useManagerApartment();
  const [residents, setResidents] = useState([]);
  const [invitations, setInvitations] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    if (!selectedApartment) { setLoading(false); return; }
    setLoading(true);
    try {
      const [res, inv] = await Promise.all([
        apartmentApi.getResidents(selectedApartment.id),
        apartmentApi.getInvitations(selectedApartment.id),
      ]);
      setResidents(res);
      setInvitations(inv);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [selectedApartment]);

  useEffect(() => { load(); }, [load]);

  const handleGenerateInvite = async () => {
    try {
      await apartmentApi.createInvitation(selectedApartment.id, { maxUses: 50, validDays: 30 });
      toast.success('New invitation code generated');
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (aptLoading || loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Residents & Invitation Codes</h1>
          <p className="page-subtitle">Manage verified residents and generate apartment invitation codes</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={handleGenerateInvite}>
          <KeyRound size={16} /> Generate Invitation Code
        </button>
      </div>

      <div className="card" style={{ marginBottom: '1.25rem' }}>
        <div className="card-title">Active Invitation Codes</div>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.75rem' }}>
          {invitations.map((inv) => (
            <div key={inv.id} style={{ padding: '0.7rem 1rem', borderRadius: 8, background: 'var(--surface-alt)', border: '1px solid var(--border)', display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
              <div>
                <div style={{ fontWeight: 700, fontFamily: 'monospace', fontSize: '0.98rem' }}>{inv.code}</div>
                <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)' }}>Used {inv.usedCount}/{inv.maxUses} · Expires {formatDateTime(inv.expiresAt)}</div>
              </div>
              <button type="button" className="btn btn-sm btn-secondary" onClick={() => { navigator.clipboard.writeText(inv.code); toast.success('Copied!'); }}>
                <Copy size={14} />
              </button>
            </div>
          ))}
        </div>
      </div>

      <div className="card">
        <div className="card-title">Registered Residents ({residents.length})</div>
        <DataTable
          data={residents}
          columns={[
            { header: 'Name', accessor: 'fullName' },
            { header: 'Flat', render: (r) => `${r.blockName || ''} ${r.flatNumber}`, accessor: 'flatNumber' },
            { header: 'Email', accessor: 'email' },
            { header: 'Mobile', accessor: 'mobileNumber' },
            { header: 'Family', accessor: 'familyMembers' },
            { header: 'Verified', render: (r) => <span className={`badge ${r.verified ? 'badge-success' : 'badge-warning'}`}>{r.verified ? 'Verified' : 'Pending'}</span>, accessor: 'verified' },
          ]}
        />
      </div>
    </div>
  );
}
