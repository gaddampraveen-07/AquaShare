import { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import toast from 'react-hot-toast';
import { authApi } from '../../services/aquashareService';
import { getErrorMessage } from '../../utils/formatters';

export default function ResetPasswordPage() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const [token, setToken] = useState(params.get('token') || '');
  const [newPassword, setNewPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await authApi.resetPassword({ token, newPassword });
      toast.success('Password reset successfully. Please sign in.');
      navigate('/login');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '1.5rem' }}>
      <form className="card" style={{ maxWidth: 440, width: '100%' }} onSubmit={handleSubmit}>
        <h2 style={{ marginBottom: '0.75rem' }}>Reset Password</h2>
        <div className="form-group">
          <label className="form-label">Reset Token</label>
          <input required value={token} onChange={(e) => setToken(e.target.value)} />
        </div>
        <div className="form-group">
          <label className="form-label">New Password</label>
          <input type="password" required minLength={8} value={newPassword} onChange={(e) => setNewPassword(e.target.value)} />
        </div>
        <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
          {loading ? 'Updating...' : 'Reset Password'}
        </button>
        <div style={{ marginTop: '1rem', fontSize: '0.86rem' }}>
          <Link to="/login">Back to Login</Link>
        </div>
      </form>
    </div>
  );
}
