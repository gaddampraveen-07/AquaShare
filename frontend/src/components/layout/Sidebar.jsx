import { NavLink } from 'react-router-dom';
import {
  Activity, AlertTriangle, BarChart3, Bell, Building2, ClipboardList, Droplets,
  FileText, Home, IndianRupee, LayoutDashboard, Megaphone, MessageSquareWarning,
  Navigation, Settings, Share2, ShieldCheck, Star, Truck, UserCheck, UserCircle, Users
} from 'lucide-react';

const NAV_BY_ROLE = {
  APARTMENT_MANAGER: [
    { to: '/manager/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/manager/apartments', label: 'Apartment Setup', icon: Building2 },
    { to: '/manager/tanks', label: 'Water Tanks', icon: Droplets },
    { to: '/manager/consumption', label: 'Consumption History', icon: Activity },
    { to: '/manager/predictions', label: 'Shortage Predictions', icon: AlertTriangle },
    { to: '/manager/book-tanker', label: 'Book Tanker', icon: Truck },
    { to: '/manager/emergency-booking', label: 'Emergency Booking', icon: AlertTriangle },
    { to: '/manager/track-delivery', label: 'Track & Verify', icon: Navigation },
    { to: '/manager/shared-orders', label: 'Shared Orders', icon: Share2 },
    { to: '/manager/residents', label: 'Residents & Codes', icon: Users },
    { to: '/manager/expenses', label: 'Expenses', icon: IndianRupee },
    { to: '/manager/analytics', label: 'Analytics & CSV', icon: BarChart3 },
    { to: '/manager/complaints', label: 'Complaints', icon: MessageSquareWarning },
    { to: '/notifications', label: 'Notifications', icon: Bell },
    { to: '/profile', label: 'Profile', icon: UserCircle },
  ],
  RESIDENT: [
    { to: '/resident/dashboard', label: 'Dashboard', icon: Home },
    { to: '/resident/water', label: 'Water Availability', icon: Droplets },
    { to: '/resident/deliveries', label: 'Upcoming Deliveries', icon: Truck },
    { to: '/resident/report-issue', label: 'Report Issue', icon: MessageSquareWarning },
    { to: '/resident/complaints', label: 'My Complaints', icon: ClipboardList },
    { to: '/resident/announcements', label: 'Announcements', icon: Megaphone },
    { to: '/notifications', label: 'Notifications', icon: Bell },
    { to: '/profile', label: 'Profile', icon: UserCircle },
  ],
  TANKER_SUPPLIER: [
    { to: '/supplier/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/supplier/tankers', label: 'Tanker Fleet', icon: Truck },
    { to: '/supplier/drivers', label: 'Drivers', icon: UserCheck },
    { to: '/supplier/requests', label: 'Incoming Requests', icon: AlertTriangle },
    { to: '/supplier/deliveries', label: 'Active Deliveries', icon: Navigation },
    { to: '/supplier/history', label: 'Booking History', icon: ClipboardList },
    { to: '/supplier/revenue', label: 'Revenue & Ratings', icon: Star },
    { to: '/notifications', label: 'Notifications', icon: Bell },
    { to: '/profile', label: 'Profile', icon: UserCircle },
  ],
  DRIVER: [
    { to: '/driver/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/driver/deliveries', label: 'Assigned Deliveries', icon: Truck },
    { to: '/driver/active', label: 'Active Delivery & GPS', icon: Navigation },
    { to: '/driver/verify', label: 'OTP Verification', icon: ShieldCheck },
    { to: '/driver/history', label: 'Delivery History', icon: ClipboardList },
    { to: '/notifications', label: 'Notifications', icon: Bell },
    { to: '/profile', label: 'Profile', icon: UserCircle },
  ],
  ADMIN: [
    { to: '/admin/dashboard', label: 'Overview', icon: LayoutDashboard },
    { to: '/admin/users', label: 'User Management', icon: Users },
    { to: '/admin/apartments', label: 'Apartments', icon: Building2 },
    { to: '/admin/suppliers', label: 'Supplier Verification', icon: ShieldCheck },
    { to: '/admin/bookings', label: 'All Bookings', icon: Truck },
    { to: '/admin/complaints', label: 'Complaints', icon: MessageSquareWarning },
    { to: '/admin/reports', label: 'Platform Reports', icon: BarChart3 },
    { to: '/admin/audit-logs', label: 'Audit Logs', icon: FileText },
    { to: '/admin/settings', label: 'System Settings', icon: Settings },
    { to: '/profile', label: 'Profile', icon: UserCircle },
  ],
};

export default function Sidebar({ roles = [], collapsed, mobileOpen, onCloseMobile }) {
  const primaryRole = roles.find((r) => NAV_BY_ROLE[r]) || 'RESIDENT';
  const items = NAV_BY_ROLE[primaryRole] || [];

  return (
    <aside className={`sidebar ${collapsed ? 'collapsed' : ''} ${mobileOpen ? 'mobile-open' : ''}`}>
      <div className="sidebar-brand">
        <div className="sidebar-brand-icon">
          <Droplets size={20} />
        </div>
        {!collapsed && <span>AquaShare</span>}
      </div>
      {!collapsed && (
        <div className="sidebar-role-tag">{primaryRole.replace('_', ' ')} PORTAL</div>
      )}
      <nav className="sidebar-nav">
        {items.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.to}
              to={item.to}
              onClick={onCloseMobile}
              className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
              title={item.label}
            >
              <Icon size={18} style={{ flexShrink: 0 }} />
              {!collapsed && <span>{item.label}</span>}
            </NavLink>
          );
        })}
      </nav>
    </aside>
  );
}
