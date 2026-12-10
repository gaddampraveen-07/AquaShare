import { useEffect, useState } from 'react';
import { useAuth } from '../../hooks/useAuth';
import { complaintApi } from '../../services/aquashareService';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatDateTime } from '../../utils/formatters';

export default function ResidentAnnouncementsPage() {
  const { user } = useAuth();
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    complaintApi.getAnnouncements(user?.apartmentId).then(setList).finally(() => setLoading(false));
  }, [user]);

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Announcements</h1>
          <p className="page-subtitle">Notices from your apartment management and AquaShare</p>
        </div>
      </div>
      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.85rem' }}>
        {list.map((a) => (
          <div key={a.id} className="card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.35rem' }}>
              <strong>{a.title}</strong>
              <span className="badge badge-info">{a.apartmentName}</span>
            </div>
            <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>{a.content}</p>
            <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)', marginTop: '0.45rem' }}>
              Posted by {a.authorName} · {formatDateTime(a.createdAt)}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
