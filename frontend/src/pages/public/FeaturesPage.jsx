import { PublicFooter, PublicNav } from './PublicChrome';

export default function FeaturesPage() {
  const modules = [
    { role: 'Apartment Manager', items: ['Multi-tank inventory & readings', 'Weighted moving average shortage forecasts', 'Normal & Emergency tanker booking', 'Shared neighborhood tanker pooling', 'Resident invitation codes & expense ledger'] },
    { role: 'Resident', items: ['Live apartment water availability & depletion ETA', 'Shortage alerts & announcements', 'Upcoming tanker delivery schedule', 'Leakage & water quality issue reporting', 'Monthly water charge visibility'] },
    { role: 'Tanker Supplier', items: ['Admin-verified supplier onboarding', 'Fleet tanker capacity & pricing management', 'Driver registration & assignment', 'Priority-ranked booking queue', 'Revenue tracking & customer ratings'] },
    { role: 'Driver', items: ['Mobile-friendly delivery queue', 'One-tap lifecycle status progression', 'Explicit GPS vs simulated location sharing', '6-digit OTP delivery confirmation', 'Completed delivery history'] },
    { role: 'Administrator', items: ['Supplier verification workflow', 'User account activation controls', 'Configurable prediction & allocation weights', 'System-wide audit logs', 'Cross-platform analytics & announcements'] },
  ];

  return (
    <div>
      <PublicNav />
      <main style={{ maxWidth: 1120, margin: '2.5rem auto', padding: '0 1.5rem' }}>
        <h1 className="page-title" style={{ marginBottom: '1.25rem' }}>Platform Capabilities by Role</h1>
        <div className="grid grid-3">
          {modules.map((m) => (
            <div key={m.role} className="card">
              <h3 style={{ color: 'var(--primary)', fontWeight: 700, marginBottom: '0.65rem' }}>{m.role}</h3>
              <ul style={{ paddingLeft: '1.1rem', color: 'var(--text-muted)', fontSize: '0.9rem', display: 'flex', flexDirection: 'column', gap: '0.35rem' }}>
                {m.items.map((i) => <li key={i}>{i}</li>)}
              </ul>
            </div>
          ))}
        </div>
      </main>
      <PublicFooter />
    </div>
  );
}
