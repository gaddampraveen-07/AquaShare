import api from './api';

export const authApi = {
  login: (data) => api.post('/auth/login', data).then((r) => r.data),
  register: (data) => api.post('/auth/register', data).then((r) => r.data),
  refresh: () => api.post('/auth/refresh').then((r) => r.data),
  logout: () => api.post('/auth/logout').then((r) => r.data),
  me: () => api.get('/auth/me').then((r) => r.data),
  updateProfile: (data) => api.put('/auth/profile', data).then((r) => r.data),
  changePassword: (data) => api.post('/auth/change-password', data).then((r) => r.data),
  forgotPassword: (data) => api.post('/auth/forgot-password', data).then((r) => r.data),
  resetPassword: (data) => api.post('/auth/reset-password', data).then((r) => r.data),
};

export const apartmentApi = {
  getMyApartments: () => api.get('/apartments/my').then((r) => r.data),
  create: (data) => api.post('/apartments', data).then((r) => r.data),
  getById: (id) => api.get(`/apartments/${id}`).then((r) => r.data),
  update: (id, data) => api.put(`/apartments/${id}`, data).then((r) => r.data),
  getDashboard: (id) => api.get(`/apartments/${id}/dashboard`).then((r) => r.data),
  getResidents: (id) => api.get(`/apartments/${id}/residents`).then((r) => r.data),
  getInvitations: (id) => api.get(`/apartments/${id}/invitations`).then((r) => r.data),
  createInvitation: (id, data) => api.post(`/apartments/${id}/invitations`, data).then((r) => r.data),
};

export const waterApi = {
  getTanks: (aptId) => api.get(`/apartments/${aptId}/tanks`).then((r) => r.data),
  addTank: (aptId, data) => api.post(`/apartments/${aptId}/tanks`, data).then((r) => r.data),
  updateMaintenance: (tankId, data) => api.put(`/tanks/${tankId}/maintenance`, data).then((r) => r.data),
  recordReading: (tankId, data) => api.post(`/tanks/${tankId}/readings`, data).then((r) => r.data),
  getReadings: (tankId, page = 0, size = 15) => api.get(`/tanks/${tankId}/readings`, { params: { page, size } }).then((r) => r.data),
  getConsumption: (aptId, params) => api.get(`/apartments/${aptId}/consumption`, { params }).then((r) => r.data),
  getPrediction: (aptId) => api.get(`/apartments/${aptId}/prediction`).then((r) => r.data),
  getPredictionHistory: (aptId) => api.get(`/apartments/${aptId}/predictions/history`).then((r) => r.data),
};

export const bookingApi = {
  getAvailableSuppliers: () => api.get('/suppliers/available').then((r) => r.data),
  getRecommendations: (params) => api.get('/tankers/recommendations', { params }).then((r) => r.data),
  createBooking: (data) => api.post('/bookings', data).then((r) => r.data),
  createEmergencyBooking: (data) => api.post('/bookings/emergency', data).then((r) => r.data),
  getBookings: (params) => api.get('/bookings', { params }).then((r) => r.data),
  getBooking: (id) => api.get(`/bookings/${id}`).then((r) => r.data),
  updateStatus: (id, data) => api.patch(`/bookings/${id}/status`, data).then((r) => r.data),
  cancelBooking: (id, reason) => api.patch(`/bookings/${id}/cancel`, { reason }).then((r) => r.data),
  assignDriver: (id, driverId) => api.patch(`/bookings/${id}/assign-driver`, { driverId }).then((r) => r.data),
  submitFeedback: (data) => api.post('/feedback', data).then((r) => r.data),
};

export const sharedOrderApi = {
  create: (data) => api.post('/shared-orders', data).then((r) => r.data),
  getNearby: (apartmentId) => api.get('/shared-orders/nearby', { params: { apartmentId } }).then((r) => r.data),
  getById: (id) => api.get(`/shared-orders/${id}`).then((r) => r.data),
  join: (id, data) => api.post(`/shared-orders/${id}/join`, data).then((r) => r.data),
  leave: (id, apartmentId) => api.post(`/shared-orders/${id}/leave`, null, { params: { apartmentId } }).then((r) => r.data),
  confirm: (id, data) => api.post(`/shared-orders/${id}/confirm`, data).then((r) => r.data),
};

export const supplierApi = {
  getDashboard: () => api.get('/supplier/dashboard').then((r) => r.data),
  getTankers: () => api.get('/supplier/tankers').then((r) => r.data),
  addTanker: (data) => api.post('/supplier/tankers', data).then((r) => r.data),
  updateTanker: (id, data) => api.put(`/supplier/tankers/${id}`, data).then((r) => r.data),
  getDrivers: () => api.get('/supplier/drivers').then((r) => r.data),
  createDriver: (data) => api.post('/supplier/drivers', data).then((r) => r.data),
  getBookings: (params) => api.get('/supplier/bookings', { params }).then((r) => r.data),
};

export const driverApi = {
  getProfile: () => api.get('/driver/profile').then((r) => r.data),
  getDeliveries: () => api.get('/driver/deliveries').then((r) => r.data),
  updateStatus: (id, data) => api.patch(`/driver/deliveries/${id}/status`, data).then((r) => r.data),
  updateLocation: (id, data) => api.post(`/driver/deliveries/${id}/location`, data).then((r) => r.data),
  generateOtp: (bookingId) => api.post(`/deliveries/${bookingId}/generate-otp`).then((r) => r.data),
  verifyOtp: (bookingId, data) => api.post(`/deliveries/${bookingId}/verify-otp`, data).then((r) => r.data),
};

export const expenseApi = {
  getExpenses: (apartmentId, page = 0, size = 20) => api.get('/expenses', { params: { apartmentId, page, size } }).then((r) => r.data),
  createExpense: (data) => api.post('/expenses', data).then((r) => r.data),
  simulatePayment: (id) => api.post(`/expenses/${id}/simulate-payment`).then((r) => r.data),
};

export const analyticsApi = {
  getConsumption: (params) => api.get('/analytics/consumption', { params }).then((r) => r.data),
  getExpenses: (params) => api.get('/analytics/expenses', { params }).then((r) => r.data),
  getBookings: (params) => api.get('/analytics/bookings', { params }).then((r) => r.data),
  getSupplierPerformance: () => api.get('/analytics/supplier-performance').then((r) => r.data),
  exportCsv: (apartmentId) => api.get('/analytics/export-csv', { params: { apartmentId }, responseType: 'blob' }).then((r) => r.data),
};

export const notificationApi = {
  getAll: (page = 0, size = 25) => api.get('/notifications', { params: { page, size } }).then((r) => r.data),
  getUnreadCount: () => api.get('/notifications/unread-count').then((r) => r.data),
  markRead: (id) => api.patch(`/notifications/${id}/read`).then((r) => r.data),
  markAllRead: () => api.patch('/notifications/read-all').then((r) => r.data),
};

export const complaintApi = {
  create: (data) => api.post('/complaints', data).then((r) => r.data),
  getAll: (params) => api.get('/complaints', { params }).then((r) => r.data),
  updateStatus: (id, data) => api.patch(`/complaints/${id}/status`, data).then((r) => r.data),
  getAnnouncements: (apartmentId) => api.get('/announcements', { params: { apartmentId } }).then((r) => r.data),
  createAnnouncement: (data) => api.post('/announcements', data).then((r) => r.data),
};

export const residentApi = {
  getDashboard: () => api.get('/resident/dashboard').then((r) => r.data),
};

export const adminApi = {
  getDashboard: () => api.get('/admin/dashboard').then((r) => r.data),
  getUsers: (page = 0, size = 20) => api.get('/admin/users', { params: { page, size } }).then((r) => r.data),
  updateUserStatus: (id, active) => api.patch(`/admin/users/${id}/status`, { active }).then((r) => r.data),
  getSuppliers: () => api.get('/admin/suppliers').then((r) => r.data),
  approveSupplier: (id, remarks) => api.patch(`/admin/suppliers/${id}/approve`, { remarks }).then((r) => r.data),
  rejectSupplier: (id, remarks) => api.patch(`/admin/suppliers/${id}/reject`, { remarks }).then((r) => r.data),
  getAuditLogs: (page = 0, size = 25) => api.get('/admin/audit-logs', { params: { page, size } }).then((r) => r.data),
  getSettings: () => api.get('/admin/settings').then((r) => r.data),
  updateSettings: (updates) => api.put('/admin/settings', updates).then((r) => r.data),
};
