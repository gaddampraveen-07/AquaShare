import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import ProtectedRoute from './ProtectedRoute';
import RoleBasedRoute from './RoleBasedRoute';
import DashboardLayout from '../components/layout/DashboardLayout';

// Public
import LandingPage from '../pages/public/LandingPage';
import AboutPage from '../pages/public/AboutPage';
import HowItWorksPage from '../pages/public/HowItWorksPage';
import FeaturesPage from '../pages/public/FeaturesPage';
import ContactPage from '../pages/public/ContactPage';
import LoginPage from '../pages/public/LoginPage';
import RegisterPage from '../pages/public/RegisterPage';
import ForgotPasswordPage from '../pages/public/ForgotPasswordPage';
import ResetPasswordPage from '../pages/public/ResetPasswordPage';
import UnauthorizedPage from '../pages/public/UnauthorizedPage';
import NotFoundPage from '../pages/public/NotFoundPage';

// Shared
import NotificationsPage from '../pages/shared/NotificationsPage';
import ProfilePage from '../pages/shared/ProfilePage';

// Manager
import ManagerDashboard from '../pages/manager/ManagerDashboard';
import ApartmentManagementPage from '../pages/manager/ApartmentManagementPage';
import TankManagementPage from '../pages/manager/TankManagementPage';
import ConsumptionHistoryPage from '../pages/manager/ConsumptionHistoryPage';
import ShortagePredictionsPage from '../pages/manager/ShortagePredictionsPage';
import BookTankerPage from '../pages/manager/BookTankerPage';
import EmergencyBookingPage from '../pages/manager/EmergencyBookingPage';
import TrackDeliveryPage from '../pages/manager/TrackDeliveryPage';
import SharedOrdersPage from '../pages/manager/SharedOrdersPage';
import ResidentManagementPage from '../pages/manager/ResidentManagementPage';
import ExpensesPage from '../pages/manager/ExpensesPage';
import AnalyticsPage from '../pages/manager/AnalyticsPage';
import ComplaintsPage from '../pages/manager/ComplaintsPage';

// Resident
import ResidentDashboard from '../pages/resident/ResidentDashboard';
import ResidentWaterPage from '../pages/resident/ResidentWaterPage';
import ResidentDeliveriesPage from '../pages/resident/ResidentDeliveriesPage';
import ResidentReportIssuePage from '../pages/resident/ResidentReportIssuePage';
import ResidentComplaintsPage from '../pages/resident/ResidentComplaintsPage';
import ResidentAnnouncementsPage from '../pages/resident/ResidentAnnouncementsPage';

// Supplier
import SupplierDashboard from '../pages/supplier/SupplierDashboard';
import SupplierTankersPage from '../pages/supplier/SupplierTankersPage';
import SupplierDriversPage from '../pages/supplier/SupplierDriversPage';
import SupplierBookingsPage from '../pages/supplier/SupplierBookingsPage';
import SupplierRevenuePage from '../pages/supplier/SupplierRevenuePage';

// Driver
import DriverDashboard from '../pages/driver/DriverDashboard';
import DriverDeliveriesPage from '../pages/driver/DriverDeliveriesPage';
import DriverActiveDeliveryPage from '../pages/driver/DriverActiveDeliveryPage';
import DriverVerificationPage from '../pages/driver/DriverVerificationPage';

// Admin
import AdminDashboard from '../pages/admin/AdminDashboard';
import AdminUsersPage from '../pages/admin/AdminUsersPage';
import AdminSuppliersPage from '../pages/admin/AdminSuppliersPage';
import {
  AdminApartmentsPage,
  AdminAuditLogsPage,
  AdminBookingsPage,
  AdminComplaintsPage,
  AdminReportsPage,
} from '../pages/admin/AdminOperationsPages';
import AdminSettingsPage from '../pages/admin/AdminSettingsPage';

export default function AppRouter() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Public Routes */}
        <Route path="/" element={<LandingPage />} />
        <Route path="/about" element={<AboutPage />} />
        <Route path="/how-it-works" element={<HowItWorksPage />} />
        <Route path="/features" element={<FeaturesPage />} />
        <Route path="/contact" element={<ContactPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/forgot-password" element={<ForgotPasswordPage />} />
        <Route path="/reset-password" element={<ResetPasswordPage />} />
        <Route path="/unauthorized" element={<UnauthorizedPage />} />

        {/* Protected Application Routes */}
        <Route element={<ProtectedRoute />}>
          <Route element={<DashboardLayout />}>
            <Route path="/notifications" element={<NotificationsPage />} />
            <Route path="/profile" element={<ProfilePage />} />

            {/* Apartment Manager */}
            <Route element={<RoleBasedRoute allowedRoles={['APARTMENT_MANAGER', 'ADMIN']} />}>
              <Route path="/manager/dashboard" element={<ManagerDashboard />} />
              <Route path="/manager/apartments" element={<ApartmentManagementPage />} />
              <Route path="/manager/tanks" element={<TankManagementPage />} />
              <Route path="/manager/consumption" element={<ConsumptionHistoryPage />} />
              <Route path="/manager/predictions" element={<ShortagePredictionsPage />} />
              <Route path="/manager/book-tanker" element={<BookTankerPage />} />
              <Route path="/manager/emergency-booking" element={<EmergencyBookingPage />} />
              <Route path="/manager/track-delivery" element={<TrackDeliveryPage />} />
              <Route path="/manager/shared-orders" element={<SharedOrdersPage />} />
              <Route path="/manager/residents" element={<ResidentManagementPage />} />
              <Route path="/manager/expenses" element={<ExpensesPage />} />
              <Route path="/manager/analytics" element={<AnalyticsPage />} />
              <Route path="/manager/complaints" element={<ComplaintsPage />} />
            </Route>

            {/* Resident */}
            <Route element={<RoleBasedRoute allowedRoles={['RESIDENT']} />}>
              <Route path="/resident/dashboard" element={<ResidentDashboard />} />
              <Route path="/resident/water" element={<ResidentWaterPage />} />
              <Route path="/resident/deliveries" element={<ResidentDeliveriesPage />} />
              <Route path="/resident/report-issue" element={<ResidentReportIssuePage />} />
              <Route path="/resident/complaints" element={<ResidentComplaintsPage />} />
              <Route path="/resident/announcements" element={<ResidentAnnouncementsPage />} />
            </Route>

            {/* Tanker Supplier */}
            <Route element={<RoleBasedRoute allowedRoles={['TANKER_SUPPLIER']} />}>
              <Route path="/supplier/dashboard" element={<SupplierDashboard />} />
              <Route path="/supplier/tankers" element={<SupplierTankersPage />} />
              <Route path="/supplier/drivers" element={<SupplierDriversPage />} />
              <Route path="/supplier/requests" element={<SupplierBookingsPage mode="requests" />} />
              <Route path="/supplier/deliveries" element={<SupplierBookingsPage mode="active" />} />
              <Route path="/supplier/history" element={<SupplierBookingsPage mode="history" />} />
              <Route path="/supplier/revenue" element={<SupplierRevenuePage />} />
            </Route>

            {/* Driver */}
            <Route element={<RoleBasedRoute allowedRoles={['DRIVER']} />}>
              <Route path="/driver/dashboard" element={<DriverDashboard />} />
              <Route path="/driver/deliveries" element={<DriverDeliveriesPage historyOnly={false} />} />
              <Route path="/driver/active" element={<DriverActiveDeliveryPage />} />
              <Route path="/driver/verify" element={<DriverVerificationPage />} />
              <Route path="/driver/history" element={<DriverDeliveriesPage historyOnly={true} />} />
            </Route>

            {/* Admin */}
            <Route element={<RoleBasedRoute allowedRoles={['ADMIN']} />}>
              <Route path="/admin/dashboard" element={<AdminDashboard />} />
              <Route path="/admin/users" element={<AdminUsersPage />} />
              <Route path="/admin/apartments" element={<AdminApartmentsPage />} />
              <Route path="/admin/suppliers" element={<AdminSuppliersPage />} />
              <Route path="/admin/bookings" element={<AdminBookingsPage />} />
              <Route path="/admin/complaints" element={<AdminComplaintsPage />} />
              <Route path="/admin/reports" element={<AdminReportsPage />} />
              <Route path="/admin/audit-logs" element={<AdminAuditLogsPage />} />
              <Route path="/admin/settings" element={<AdminSettingsPage />} />
            </Route>
          </Route>
        </Route>

        <Route path="/manager" element={<Navigate to="/manager/dashboard" replace />} />
        <Route path="/resident" element={<Navigate to="/resident/dashboard" replace />} />
        <Route path="/supplier" element={<Navigate to="/supplier/dashboard" replace />} />
        <Route path="/driver" element={<Navigate to="/driver/dashboard" replace />} />
        <Route path="/admin" element={<Navigate to="/admin/dashboard" replace />} />

        <Route path="/404" element={<NotFoundPage />} />
        <Route path="*" element={<Navigate to="/404" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
