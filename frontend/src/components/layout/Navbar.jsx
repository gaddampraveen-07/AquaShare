import { LogOut, Menu, Moon, Sun } from 'lucide-react';
import { useAuth } from '../../hooks/useAuth';
import { useTheme } from '../../context/ThemeContext';
import NotificationDropdown from '../common/NotificationDropdown';

export default function Navbar({ onToggleSidebar }) {
  const { user, logout } = useAuth();
  const { darkMode, toggleTheme } = useTheme();
  const initials = (user?.fullName || 'U')
    .split(' ')
    .map((s) => s[0])
    .join('')
    .slice(0, 2)
    .toUpperCase();

  return (
    <header className="topbar">
      <div style={{ display: 'flex', alignItems: 'center', gap: '0.85rem' }}>
        <button type="button" className="btn btn-secondary btn-sm" onClick={onToggleSidebar} aria-label="Toggle Menu">
          <Menu size={18} />
        </button>
        <div>
          <div style={{ fontWeight: 700, fontSize: '0.94rem', color: 'var(--text)' }}>
            {user?.apartmentName || 'AquaShare Workspace'}
          </div>
          <div style={{ fontSize: '0.74rem', color: 'var(--text-muted)' }}>
            {(user?.roles?.[0] || '').replace('_', ' ')} Console
          </div>
        </div>
      </div>

      <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
        <button type="button" className="btn btn-secondary btn-sm" onClick={toggleTheme} aria-label="Toggle Dark Mode">
          {darkMode ? <Sun size={16} /> : <Moon size={16} />}
        </button>
        <NotificationDropdown />
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.55rem', paddingLeft: '0.45rem', borderLeft: '1px solid var(--border)' }}>
          <div style={{ width: 34, height: 34, borderRadius: '50%', background: 'var(--primary)', color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center', fontWeight: 700, fontSize: '0.8rem' }}>
            {initials}
          </div>
          <div style={{ textAlign: 'left', lineHeight: 1.2 }}>
            <div style={{ fontWeight: 600, fontSize: '0.84rem' }}>{user?.fullName}</div>
            <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>{user?.email}</div>
          </div>
        </div>
        <button type="button" className="btn btn-secondary btn-sm" onClick={logout} title="Logout">
          <LogOut size={16} />
        </button>
      </div>
    </header>
  );
}
