import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { useAuth } from '../../hooks/useAuth';
import { complaintApi } from '../../services/aquashareService';
import { getErrorMessage } from '../../utils/formatters';

export default function ResidentReportIssuePage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ category: 'LEAKAGE', title: '', description: '' });
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await complaintApi.create({ ...form, apartmentId: user.apartmentId });
      toast.success('Issue reported to apartment manager');
      navigate('/resident/complaints');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Report Water Issue</h1>
          <p className="page-subtitle">Report leakage, water quality, or supply availability concerns</p>
        </div>
      </div>

      <form className="card" style={{ maxWidth: 620 }} onSubmit={handleSubmit}>
        <div className="form-group">
          <label className="form-label">Issue Category</label>
          <select value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
            <option value="LEAKAGE">Water Leakage</option>
            <option value="WATER_QUALITY">Water Quality Concern</option>
            <option value="AVAILABILITY">Low Pressure / Availability</option>
            <option value="OTHER">Other</option>
          </select>
        </div>
        <div className="form-group">
          <label className="form-label">Title</label>
          <input required value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} placeholder="Pipe leak near Block A basement" />
        </div>
        <div className="form-group">
          <label className="form-label">Description</label>
          <textarea rows={4} required value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} placeholder="Provide location and urgency details..." />
        </div>
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Submitting...' : 'Submit Complaint'}
        </button>
      </form>
    </div>
  );
}
