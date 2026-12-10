export const formatLitres = (val) => {
  const n = Number(val || 0);
  return `${n.toLocaleString('en-IN', { maximumFractionDigits: 1 })} L`;
};

export const formatCurrency = (val) => {
  const n = Number(val || 0);
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 2,
  }).format(n);
};

export const formatDateTime = (iso) => {
  if (!iso) return '—';
  return new Date(iso).toLocaleString('en-IN', {
    timeZone: 'Asia/Kolkata',
    dateStyle: 'medium',
    timeStyle: 'short',
  });
};

export const formatHours = (hours) => {
  const n = Number(hours || 0);
  if (n >= 900) return 'Stable (0 usage)';
  return `${n.toFixed(1)} hrs`;
};

export const getRoleHomePath = (roles = []) => {
  if (roles.includes('ADMIN')) return '/admin/dashboard';
  if (roles.includes('APARTMENT_MANAGER')) return '/manager/dashboard';
  if (roles.includes('RESIDENT')) return '/resident/dashboard';
  if (roles.includes('TANKER_SUPPLIER')) return '/supplier/dashboard';
  if (roles.includes('DRIVER')) return '/driver/dashboard';
  return '/';
};

export const getRiskBadgeClass = (risk) => {
  switch (risk) {
    case 'CRITICAL': return 'badge-critical';
    case 'HIGH': return 'badge-high';
    case 'LOW': return 'badge-low';
    default: return 'badge-normal';
  }
};

export const getErrorMessage = (err, fallback = 'Something went wrong') => {
  if (err?.response?.data?.fieldErrors) {
    const first = Object.values(err.response.data.fieldErrors)[0];
    if (first) return first;
  }
  if (err?.response?.status === 404 && !err?.response?.data?.message) {
    return 'API endpoint not found (404). Ensure the Spring Boot backend is running and VITE_API_BASE_URL is configured.';
  }
  return err?.response?.data?.message || err?.message || fallback;
};
