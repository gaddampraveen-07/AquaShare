import { Link } from 'react-router-dom';
import { Activity, ArrowRight, BarChart3, Clock, Share2, ShieldCheck, Truck } from 'lucide-react';
import { PublicFooter, PublicNav } from './PublicChrome';

export default function LandingPage() {
  return (
    <div>
      <PublicNav />
      <section style={{ padding: '4.5rem 1.5rem 3.5rem', background: 'linear-gradient(180deg, #E0F2FE 0%, #F8FAFC 100%)' }}>
        <div style={{ maxWidth: 1100, margin: '0 auto', textAlign: 'center' }}>
          <span className="badge badge-info" style={{ marginBottom: '1rem', fontSize: '0.82rem' }}>
            Smart Water Governance for Residential Apartments & Tanker Fleets
          </span>
          <h1 style={{ fontSize: 'clamp(2rem, 4vw, 3.1rem)', fontWeight: 800, color: '#0F172A', lineHeight: 1.15, letterSpacing: '-0.03em' }}>
            Predict Water Shortages Early. Coordinate Tankers Smarter.
          </h1>
          <p style={{ maxWidth: 720, margin: '1.15rem auto 2rem', color: '#334155', fontSize: '1.08rem' }}>
            AquaShare connects apartment managers, residents, verified water tanker suppliers, and drivers on one centralized platform—with weighted moving average depletion forecasts, Haversine tanker allocation, shared neighborhood orders, and OTP-verified deliveries.
          </p>
          <div style={{ display: 'flex', justifyContent: 'center', gap: '0.9rem', flexWrap: 'wrap' }}>
            <Link to="/login" className="btn btn-primary" style={{ padding: '0.75rem 1.5rem', fontSize: '0.98rem' }}>
              Launch Live Demo <ArrowRight size={17} />
            </Link>
            <Link to="/register" className="btn btn-secondary" style={{ padding: '0.75rem 1.5rem', fontSize: '0.98rem' }}>
              Register Community or Supplier
            </Link>
          </div>
        </div>
      </section>

      <section style={{ maxWidth: 1160, margin: '2.5rem auto', padding: '0 1.5rem' }}>
        <div className="grid grid-3">
          {[
            { icon: Clock, title: 'Shortage Prediction Engine', desc: 'Estimates remaining hours using weighted moving average consumption and flags CRITICAL reserves before taps run dry.' },
            { icon: Truck, title: 'Smart Tanker Allocation', desc: 'Ranks nearby approved suppliers by Haversine distance, ETA, trip price, supplier rating, and capacity fit.' },
            { icon: Share2, title: 'Shared Tanker Ordering', desc: 'Nearby apartments pool water needs into a single 10,000L–20,000L tanker and split costs proportionally with BigDecimal accuracy.' },
            { icon: Activity, title: 'Emergency Prioritization', desc: 'Java PriorityQueue scores urgent shortages across severity, remaining hours, affected residents, and wait time.' },
            { icon: ShieldCheck, title: 'OTP Delivery Verification', desc: '6-digit single-use OTP confirms exact litres delivered, updates tank inventory, and generates receipts and expenses atomically.' },
            { icon: BarChart3, title: 'Real-Time Analytics & Alerts', desc: 'STOMP WebSocket shortage alerts, Recharts expenditure trends, and one-click CSV expense exports.' },
          ].map((f) => {
            const Icon = f.icon;
            return (
              <div key={f.title} className="card">
                <Icon size={24} color="var(--primary)" style={{ marginBottom: '0.65rem' }} />
                <h3 style={{ fontSize: '1.04rem', fontWeight: 700, marginBottom: '0.4rem' }}>{f.title}</h3>
                <p style={{ fontSize: '0.9rem', color: 'var(--text-muted)' }}>{f.desc}</p>
              </div>
            );
          })}
        </div>
      </section>
      <PublicFooter />
    </div>
  );
}
