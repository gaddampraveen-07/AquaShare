import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { Plus } from 'lucide-react';
import { supplierApi } from '../../services/aquashareService';
import DataTable from '../../components/common/DataTable';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { getErrorMessage } from '../../utils/formatters';

export default function SupplierDriversPage() {
  const [drivers, setDrivers] = useState([]);
  const [tankers, setTankers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showAdd, setShowAdd] = useState(false);
  const [form, setForm] = useState({ fullName: '', email: '', mobileNumber: '', password: '', licenseNumber: '', vehicleAssignedId: '' });

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [d, t] = await Promise.all([supplierApi.getDrivers(), supplierApi.getTankers()]);
      setDrivers(d);
      setTankers(t);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  const handleAdd = async (e) => {
    e.preventDefault();
    try {
      await supplierApi.createDriver({
        ...form,
        vehicleAssignedId: form.vehicleAssignedId ? Number(form.vehicleAssignedId) : null,
      });
      toast.success('Driver registered and assigned');
      setShowAdd(false);
      setForm({ fullName: '', email: '', mobileNumber: '', password: '', licenseNumber: '', vehicleAssignedId: '' });
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Driver Management</h1>
          <p className="page-subtitle">Register drivers and assign tankers in your fleet</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => setShowAdd(true)}>
          <Plus size={16} /> Register Driver
        </button>
      </div>

      <div className="card">
        <DataTable
          data={drivers}
          columns={[
            { header: 'Name', accessor: 'fullName' },
            { header: 'Email', accessor: 'email' },
            { header: 'Mobile', accessor: 'mobileNumber' },
            { header: 'License No.', accessor: 'licenseNumber' },
            { header: 'Assigned Tanker', accessor: (d) => d.vehicleRegistration || 'Unassigned' },
            { header: 'Status', render: (d) => <span className={`badge ${d.available ? 'badge-success' : 'badge-warning'}`}>{d.available ? 'Available' : 'Busy'}</span>, accessor: 'available' },
          ]}
        />
      </div>

      {showAdd && (
        <div className="modal-backdrop">
          <form className="modal-panel" onSubmit={handleAdd}>
            <h3 style={{ marginBottom: '1rem' }}>Register New Driver</h3>
            <div className="form-group">
              <label className="form-label">Full Name</label>
              <input required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
            </div>
            <div className="grid grid-2" style={{ gap: '0.75rem' }}>
              <div className="form-group">
                <label className="form-label">Email</label>
                <input type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Mobile</label>
                <input required pattern="^[6-9]\d{9}$" value={form.mobileNumber} onChange={(e) => setForm({ ...form, mobileNumber: e.target.value })} />
              </div>
            </div>
            <div className="grid grid-2" style={{ gap: '0.75rem' }}>
              <div className="form-group">
                <label className="form-label">Initial Password</label>
                <input type="password" minLength={8} required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">License Number</label>
                <input required value={form.licenseNumber} onChange={(e) => setForm({ ...form, licenseNumber: e.target.value })} />
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">Assign Default Tanker</label>
              <select value={form.vehicleAssignedId} onChange={(e) => setForm({ ...form, vehicleAssignedId: e.target.value })}>
                <option value="">None</option>
                {tankers.map((t) => <option key={t.id} value={t.id}>{t.registrationNumber} ({t.capacityLitres}L)</option>)}
              </select>
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem' }}>
              <button type="button" className="btn btn-secondary" onClick={() => setShowAdd(false)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Create Driver</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
