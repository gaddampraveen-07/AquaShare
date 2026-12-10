import { useState } from 'react';
import { Link } from 'react-router-dom';
import toast from 'react-hot-toast';
import { authApi } from '../../services/aquashareService';
import { getErrorMessage } from '../../utils/formatters';

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState('');
  const [tokenPreview, setTokenPreview] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await authApi.forgotPassword({ email });
      toast.success('Reset token generated!');
      if (res.resetTokenPreview) setTokenPreview(res.resetTokenPreview);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '1.5rem' }}>
      <div className="card" style={{ maxWidth: 440, width: '100%' }}>
        <h2 style={{ marginBottom: '0.4rem' }}>Forgot Password</h2>
        <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem', marginBottom: '1rem' }}>
          Enter your registered email to receive an expiring single-use reset token.
        </p>
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Email</label>
            <input type="email" required value={email} onChange={(e) => setEmail(e.target.value)} />
          </div>
          <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
            {loading ? 'Sending...' : 'Request Reset Token'}
          </button>
        </form>
        {tokenPreview && (
          <div className="alert-banner alert-info" style={{ marginTop: '1rem', flexDirection: 'column', gap: '0.35rem' }}>
            <div style={{ fontWeight: 600 }}>Development Reset Token:</div>
            <code style={{ fontSize: '0.78rem', wordBreak: 'break-all' }}>{tokenPreview}</code>
            <Link to={`/reset-password?token=${encodeURIComponent(tokenPreview)}`} className="btn btn-sm btn-primary">
              Proceed to Reset Password
            </Link>
          </div>
        )}
        <div style={{ marginTop: '1rem', fontSize: '0.86rem' }}>
          <Link to="/login">Back to Login</Link>
        </div>
      </div>
    </div>
  );
}
