import { Link } from 'react-router-dom';
import { Droplets } from 'lucide-react';

export function PublicNav() {
  return (
    <header style={{ background: 'var(--surface)', borderBottom: '1px solid var(--border)', padding: '0.85rem 1.5rem', position: 'sticky', top: 0, zIndex: 25 }}>
      <div style={{ maxWidth: 1200, margin: '0 auto', display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '1rem' }}>
        <Link to="/" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, fontSize: '1.2rem', color: 'var(--primary)' }}>
          <Droplets size={24} /> AquaShare
        </Link>
        <nav style={{ display: 'flex', alignItems: 'center', gap: '1.25rem', flexWrap: 'wrap', fontSize: '0.92rem' }}>
          <Link to="/about" style={{ color: 'var(--text-muted)' }}>About</Link>
          <Link to="/how-it-works" style={{ color: 'var(--text-muted)' }}>How It Works</Link>
          <Link to="/features" style={{ color: 'var(--text-muted)' }}>Features</Link>
          <Link to="/contact" style={{ color: 'var(--text-muted)' }}>Contact</Link>
          <Link to="/login" className="btn btn-secondary btn-sm">Sign In</Link>
          <Link to="/register" className="btn btn-primary btn-sm">Get Started</Link>
        </nav>
      </div>
    </header>
  );
}

export function PublicFooter() {
  return (
    <footer style={{ borderTop: '1px solid var(--border)', padding: '2rem 1.5rem', marginTop: '3rem', background: 'var(--surface)' }}>
      <div style={{ maxWidth: 1200, margin: '0 auto', display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '1rem', fontSize: '0.86rem', color: 'var(--text-muted)' }}>
        <div><strong>AquaShare</strong> — Smart Water Resource Management for Residential Communities & Tanker Fleets</div>
        <div>Hyderabad, India · Java 21 + Spring Boot + MySQL + React</div>
      </div>
    </footer>
  );
}
