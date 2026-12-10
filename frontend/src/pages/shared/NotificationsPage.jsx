import { CheckCheck } from 'lucide-react';
import { useNotifications } from '../../context/NotificationContext';
import { formatDateTime } from '../../utils/formatters';

export default function NotificationsPage() {
  const { notifications, unreadCount, markRead, markAllRead } = useNotifications();

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Notifications</h1>
          <p className="page-subtitle">Real-time alerts delivered via WebSocket ({unreadCount} unread)</p>
        </div>
        {unreadCount > 0 && (
          <button type="button" className="btn btn-primary" onClick={markAllRead}>
            <CheckCheck size={16} /> Mark All Read
          </button>
        )}
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
        {notifications.length === 0 ? (
          <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)', padding: '2.5rem' }}>
            No notifications available.
          </div>
        ) : (
          notifications.map((n) => (
            <div
              key={n.id}
              className="card"
              style={{
                borderLeft: `4px solid ${n.severity === 'CRITICAL' ? 'var(--critical)' : n.severity === 'WARNING' ? 'var(--warning)' : 'var(--primary)'}`,
                background: n.read ? 'var(--surface)' : 'var(--primary-soft)',
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                gap: '1rem',
              }}
            >
              <div>
                <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
                  <strong>{n.title}</strong>
                  <span className="badge badge-muted">{n.category}</span>
                </div>
                <p style={{ fontSize: '0.9rem', color: 'var(--text-muted)', marginTop: 4 }}>{n.message}</p>
                <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)', marginTop: 4 }}>{formatDateTime(n.createdAt)}</div>
              </div>
              {!n.read && (
                <button type="button" className="btn btn-sm btn-secondary" onClick={() => markRead(n.id)}>
                  Mark Read
                </button>
              )}
            </div>
          ))
        )}
      </div>
    </div>
  );
}
