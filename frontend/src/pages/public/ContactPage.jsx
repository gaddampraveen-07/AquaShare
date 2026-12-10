import { useState } from 'react';
import toast from 'react-hot-toast';
import { PublicFooter, PublicNav } from './PublicChrome';

export default function ContactPage() {
  const [form, setForm] = useState({ name: '', email: '', message: '' });

  const handleSubmit = (e) => {
    e.preventDefault();
    toast.success('Inquiry recorded! Our Hyderabad support team will reach out shortly.');
    setForm({ name: '', email: '', message: '' });
  };

  return (
    <div>
      <PublicNav />
      <main style={{ maxWidth: 680, margin: '2.5rem auto', padding: '0 1.5rem' }}>
        <h1 className="page-title" style={{ marginBottom: '1rem' }}>Contact AquaShare Support</h1>
        <form className="card" onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Full Name</label>
            <input required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="Rajesh Kulkarni" />
          </div>
          <div className="form-group">
            <label className="form-label">Email Address</label>
            <input type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} placeholder="manager@community.in" />
          </div>
          <div className="form-group">
            <label className="form-label">Message</label>
            <textarea rows={4} required value={form.message} onChange={(e) => setForm({ ...form, message: e.target.value })} placeholder="Tell us about your apartment or tanker fleet..." />
          </div>
          <button type="submit" className="btn btn-primary">Send Message</button>
        </form>
      </main>
      <PublicFooter />
    </div>
  );
}
