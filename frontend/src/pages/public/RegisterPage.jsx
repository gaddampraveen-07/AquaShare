import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { Droplets } from 'lucide-react';
import { useAuth } from '../../hooks/useAuth';
import { getErrorMessage, getRoleHomePath } from '../../utils/formatters';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [role, setRole] = useState('APARTMENT_MANAGER');
  const [form, setForm] = useState({
    fullName: '', email: '', mobileNumber: '', password: '',
    invitationCode: '', blockName: '', flatNumber: '', familyMembers: 3,
    businessName: '', licenseNumber: '', gstNumber: '', address: '', serviceAreas: 'Hyderabad',
    latitude: 17.4326, longitude: 78.4071, basePricePer1000l: 210,
  });
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const user = await register({ ...form, role });
      toast.success('Registration successful!');
      navigate(getRoleHomePath(user.roles), { replace: true });
    } catch (err) {
      toast.error(getErrorMessage(err, 'Registration failed'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '2rem 1rem', background: 'var(--bg)' }}>
      <div style={{ maxWidth: 540, width: '100%' }}>
        <div style={{ textAlign: 'center', marginBottom: '1.25rem' }}>
          <Link to="/" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, fontSize: '1.35rem', color: 'var(--primary)' }}>
            <Droplets size={26} /> AquaShare Registration
          </Link>
        </div>

        <form className="card" onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Account Role</label>
            <select value={role} onChange={(e) => setRole(e.target.value)}>
              <option value="APARTMENT_MANAGER">Apartment Manager</option>
              <option value="RESIDENT">Resident (Requires Invitation Code)</option>
              <option value="TANKER_SUPPLIER">Tanker Supplier (Requires Admin Approval)</option>
            </select>
          </div>

          <div className="grid grid-2" style={{ gap: '0.75rem' }}>
            <div className="form-group">
              <label className="form-label">Full Name</label>
              <input required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Mobile Number (10 digits)</label>
              <input required pattern="^[6-9]\d{9}$" value={form.mobileNumber} onChange={(e) => setForm({ ...form, mobileNumber: e.target.value })} placeholder="9876543210" />
            </div>
          </div>

          <div className="grid grid-2" style={{ gap: '0.75rem' }}>
            <div className="form-group">
              <label className="form-label">Email Address</label>
              <input type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Password (min 8 chars)</label>
              <input type="password" required minLength={8} value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
            </div>
          </div>

          {role === 'RESIDENT' && (
            <div style={{ padding: '0.85rem', background: 'var(--surface-alt)', borderRadius: 8, marginBottom: '0.9rem' }}>
              <div style={{ fontWeight: 600, fontSize: '0.86rem', marginBottom: '0.5rem' }}>Resident Apartment Verification</div>
              <div className="grid grid-2" style={{ gap: '0.75rem' }}>
                <div className="form-group">
                  <label className="form-label">Invitation Code</label>
                  <input required value={form.invitationCode} onChange={(e) => setForm({ ...form, invitationCode: e.target.value })} placeholder="JUBILEE-2026" />
                </div>
                <div className="form-group">
                  <label className="form-label">Flat Number</label>
                  <input required value={form.flatNumber} onChange={(e) => setForm({ ...form, flatNumber: e.target.value })} placeholder="A-105" />
                </div>
              </div>
              <div className="grid grid-2" style={{ gap: '0.75rem' }}>
                <div className="form-group">
                  <label className="form-label">Block / Tower</label>
                  <input value={form.blockName} onChange={(e) => setForm({ ...form, blockName: e.target.value })} placeholder="Block A" />
                </div>
                <div className="form-group">
                  <label className="form-label">Family Members</label>
                  <input type="number" min={1} value={form.familyMembers} onChange={(e) => setForm({ ...form, familyMembers: Number(e.target.value) })} />
                </div>
              </div>
            </div>
          )}

          {role === 'TANKER_SUPPLIER' && (
            <div style={{ padding: '0.85rem', background: 'var(--surface-alt)', borderRadius: 8, marginBottom: '0.9rem' }}>
              <div style={{ fontWeight: 600, fontSize: '0.86rem', marginBottom: '0.5rem' }}>Supplier Business Verification</div>
              <div className="grid grid-2" style={{ gap: '0.75rem' }}>
                <div className="form-group">
                  <label className="form-label">Business Name</label>
                  <input required value={form.businessName} onChange={(e) => setForm({ ...form, businessName: e.target.value })} />
                </div>
                <div className="form-group">
                  <label className="form-label">Water Supply License No.</label>
                  <input required value={form.licenseNumber} onChange={(e) => setForm({ ...form, licenseNumber: e.target.value })} />
                </div>
              </div>
              <div className="form-group">
                <label className="form-label">Depot Address</label>
                <input required value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} />
              </div>
              <div className="grid grid-2" style={{ gap: '0.75rem' }}>
                <div className="form-group">
                  <label className="form-label">Service Areas</label>
                  <input required value={form.serviceAreas} onChange={(e) => setForm({ ...form, serviceAreas: e.target.value })} />
                </div>
                <div className="form-group">
                  <label className="form-label">Base Price / 1000L (₹)</label>
                  <input type="number" required value={form.basePricePer1000l} onChange={(e) => setForm({ ...form, basePricePer1000l: Number(e.target.value) })} />
                </div>
              </div>
            </div>
          )}

          <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={submitting}>
            {submitting ? 'Creating Account...' : 'Create Account'}
          </button>

          <div style={{ textAlign: 'center', marginTop: '0.9rem', fontSize: '0.86rem' }}>
            Already registered? <Link to="/login">Sign in</Link>
          </div>
        </form>
      </div>
    </div>
  );
}
