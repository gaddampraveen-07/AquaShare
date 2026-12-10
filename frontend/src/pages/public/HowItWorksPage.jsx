import { PublicFooter, PublicNav } from './PublicChrome';

const STEPS = [
  { step: '1. Monitor Tank Reserves', desc: 'Apartment managers record sump and overhead tank levels (or ingest authenticated sensor readings) with strict capacity bounds.' },
  { step: '2. Predict Shortages Every 15 Mins', desc: 'Our Java prediction engine computes weighted moving average consumption and alerts managers and residents before reserves hit critical levels.' },
  { step: '3. Allocate or Share a Tanker', desc: 'Managers book the highest-scoring nearby supplier via Haversine allocation or pool demand with neighboring apartments in a Shared Order.' },
  { step: '4. Dispatch & Track Live Status', desc: 'Approved suppliers accept bookings, assign drivers, and drivers update status from Dispatched to In Transit and Arrived.' },
  { step: '5. Verify with 6-Digit OTP', desc: 'Upon arrival, the system issues a 10-minute single-use OTP to the apartment manager. Entering it records delivered litres, updates tank inventory, logs expenses, and creates a receipt.' },
];

export default function HowItWorksPage() {
  return (
    <div>
      <PublicNav />
      <main style={{ maxWidth: 920, margin: '2.5rem auto', padding: '0 1.5rem' }}>
        <h1 className="page-title" style={{ marginBottom: '1.25rem' }}>How AquaShare Works</h1>
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {STEPS.map((s) => (
            <div key={s.step} className="card">
              <h3 style={{ fontWeight: 700, color: 'var(--primary)', marginBottom: '0.35rem' }}>{s.step}</h3>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.94rem' }}>{s.desc}</p>
            </div>
          ))}
        </div>
      </main>
      <PublicFooter />
    </div>
  );
}
