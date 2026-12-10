import { Link } from 'react-router-dom';

export default function UnauthorizedPage() {
  return (
    <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '1.5rem' }}>
      <div className="card" style={{ maxWidth: 420, textAlign: 'center' }}>
        <h1 style={{ fontSize: '2rem', color: 'var(--critical)' }}>403</h1>
        <h3 style={{ margin: '0.4rem 0' }}>Unauthorized Access</h3>
        <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '1.25rem' }}>
          Your account role does not have permission to access this resource.
        </p>
        <Link to="/" className="btn btn-primary">Return Home</Link>
      </div>
    </div>
  );
}
