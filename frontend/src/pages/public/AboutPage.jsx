import { PublicFooter, PublicNav } from './PublicChrome';

export default function AboutPage() {
  return (
    <div>
      <PublicNav />
      <main style={{ maxWidth: 920, margin: '2.5rem auto', padding: '0 1.5rem' }}>
        <h1 className="page-title" style={{ marginBottom: '1rem' }}>About AquaShare</h1>
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <p>
            Rapidly growing residential communities often rely on ad-hoc phone calls and fragmented spreadsheets to manage overhead tanks, municipal water schedules, and private tanker deliveries. That reactive workflow causes unexpected dry-outs, inflated emergency tanker pricing, and zero visibility for residents.
          </p>
          <p>
            <strong>AquaShare</strong> solves this by unifying five operational stakeholders—Apartment Managers, Residents, Tanker Suppliers, Drivers, and Platform Administrators—into a transparent, auditable, database-driven platform.
          </p>
          <p>
            Built around real Hyderabad community scenarios across Jubilee Hills, Gachibowli, Madhapur, Kondapur, and Banjara Hills, AquaShare transforms emergency water procurement into predictive, collaborative resource management.
          </p>
        </div>
      </main>
      <PublicFooter />
    </div>
  );
}
