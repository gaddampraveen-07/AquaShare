import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { Megaphone } from 'lucide-react';
import { complaintApi } from '../../services/aquashareService';
import { useManagerApartment } from './useManagerApartment';
import DataTable from '../../components/common/DataTable';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatDateTime, getErrorMessage } from '../../utils/formatters';

export default function ComplaintsPage() {
  const { selectedApartment, loading: aptLoading } = useManagerApartment();
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(true);
  const [resolveTarget, setResolveTarget] = useState(null);
  const [status, setStatus] = useState('RESOLVED');
  const [notes, setNotes] = useState('');
  const [annForm, setAnnForm] = useState({ title: '', content: '' });

  const load = useCallback(async () => {
    if (!selectedApartment) { setLoading(false); return; }
    setLoading(true);
    try {
      const page = await complaintApi.getAll({ apartmentId: selectedApartment.id });
      setComplaints(page.content || []);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [selectedApartment]);

  useEffect(() => { load(); }, [load]);

  const handleResolve = async (e) => {
    e.preventDefault();
    try {
      await complaintApi.updateStatus(resolveTarget.id, { status, resolutionNotes: notes });
      toast.success('Complaint updated');
      setResolveTarget(null);
      setNotes('');
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handlePublishAnnouncement = async (e) => {
    e.preventDefault();
    try {
      await complaintApi.createAnnouncement({
        apartmentId: selectedApartment.id,
        title: annForm.title,
        content: annForm.content,
        targetRole: 'RESIDENT',
      });
      toast.success('Announcement published to residents');
      setAnnForm({ title: '', content: '' });
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (aptLoading || loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Resident Complaints & Announcements</h1>
          <p className="page-subtitle">Resolve resident water issues and broadcast community notices</p>
        </div>
      </div>

      <form className="card" style={{ marginBottom: '1.25rem' }} onSubmit={handlePublishAnnouncement}>
        <div className="card-title"><span><Megaphone size={16} style={{ verticalAlign: 'middle' }} /> Publish Resident Announcement</span></div>
        <div className="grid grid-2" style={{ gap: '0.75rem' }}>
          <div className="form-group">
            <label className="form-label">Title</label>
            <input required value={annForm.title} onChange={(e) => setAnnForm({ ...annForm, title: e.target.value })} placeholder="Tank cleaning scheduled Sunday 9 AM" />
          </div>
          <div className="form-group">
            <label className="form-label">Message</label>
            <input required value={annForm.content} onChange={(e) => setAnnForm({ ...annForm, content: e.target.value })} placeholder="Please store water for 2 hours..." />
          </div>
        </div>
        <button type="submit" className="btn btn-primary btn-sm">Publish Notice</button>
      </form>

      <div className="card">
        <DataTable
          data={complaints}
          columns={[
            { header: 'Resident', accessor: 'submittedByName' },
            { header: 'Category', render: (c) => <span className="badge badge-info">{c.category}</span>, accessor: 'category' },
            { header: 'Title', accessor: 'title' },
            { header: 'Status', render: (c) => <span className={`badge ${c.status === 'RESOLVED' ? 'badge-success' : 'badge-warning'}`}>{c.status}</span>, accessor: 'status' },
            { header: 'Created', accessor: (c) => formatDateTime(c.createdAt) },
            {
              header: 'Action',
              render: (c) => (
                <button type="button" className="btn btn-sm btn-secondary" onClick={() => { setResolveTarget(c); setStatus(c.status === 'OPEN' ? 'IN_PROGRESS' : 'RESOLVED'); }}>
                  Update
                </button>
              ),
              accessor: 'id',
            },
          ]}
        />
      </div>

      {resolveTarget && (
        <div className="modal-backdrop">
          <form className="modal-panel" onSubmit={handleResolve}>
            <h3 style={{ marginBottom: '0.6rem' }}>Update Complaint: {resolveTarget.title}</h3>
            <p style={{ fontSize: '0.86rem', color: 'var(--text-muted)', marginBottom: '0.9rem' }}>{resolveTarget.description}</p>
            <div className="form-group">
              <label className="form-label">Status</label>
              <select value={status} onChange={(e) => setStatus(e.target.value)}>
                <option value="OPEN">OPEN</option>
                <option value="IN_PROGRESS">IN_PROGRESS</option>
                <option value="RESOLVED">RESOLVED</option>
                <option value="CLOSED">CLOSED</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Resolution Notes</label>
              <textarea rows={3} value={notes} onChange={(e) => setNotes(e.target.value)} />
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem' }}>
              <button type="button" className="btn btn-secondary" onClick={() => setResolveTarget(null)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Save</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
