import { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { apartmentApi } from '../../services/aquashareService';
import { useManagerApartment } from './useManagerApartment';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { getErrorMessage } from '../../utils/formatters';

export default function ApartmentManagementPage() {
  const { selectedApartment, loading, reload } = useManagerApartment();
  const [form, setForm] = useState({
    name: '', address: '', city: 'Hyderabad', pincode: '500033',
    latitude: 17.4326, longitude: 78.4071, totalBlocks: 2, totalFlats: 40,
    residentCount: 120, monthlyWaterChargePerFlat: 650,
  });
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (selectedApartment) {
      setForm({
        name: selectedApartment.name,
        address: selectedApartment.address,
        city: selectedApartment.city,
        pincode: selectedApartment.pincode,
        latitude: selectedApartment.latitude,
        longitude: selectedApartment.longitude,
        totalBlocks: selectedApartment.totalBlocks,
        totalFlats: selectedApartment.totalFlats,
        residentCount: selectedApartment.residentCount,
        monthlyWaterChargePerFlat: selectedApartment.monthlyWaterChargePerFlat,
      });
    }
  }, [selectedApartment]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      if (selectedApartment) {
        await apartmentApi.update(selectedApartment.id, form);
        toast.success('Apartment updated');
      } else {
        await apartmentApi.create(form);
        toast.success('Apartment registered');
      }
      await reload();
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">{selectedApartment ? 'Apartment Configuration' : 'Register New Apartment'}</h1>
          <p className="page-subtitle">Configure building location, resident count, and monthly flat water charge</p>
        </div>
      </div>

      <form className="card" style={{ maxWidth: 760 }} onSubmit={handleSubmit}>
        <div className="grid grid-2" style={{ gap: '0.85rem' }}>
          <div className="form-group">
            <label className="form-label">Apartment Name</label>
            <input required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
          </div>
          <div className="form-group">
            <label className="form-label">City</label>
            <input required value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} />
          </div>
        </div>
        <div className="form-group">
          <label className="form-label">Full Address</label>
          <input required value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} />
        </div>
        <div className="grid grid-3" style={{ gap: '0.85rem' }}>
          <div className="form-group">
            <label className="form-label">Pincode</label>
            <input required value={form.pincode} onChange={(e) => setForm({ ...form, pincode: e.target.value })} />
          </div>
          <div className="form-group">
            <label className="form-label">Latitude</label>
            <input type="number" step="0.000001" required value={form.latitude} onChange={(e) => setForm({ ...form, latitude: Number(e.target.value) })} />
          </div>
          <div className="form-group">
            <label className="form-label">Longitude</label>
            <input type="number" step="0.000001" required value={form.longitude} onChange={(e) => setForm({ ...form, longitude: Number(e.target.value) })} />
          </div>
        </div>
        <div className="grid grid-4" style={{ gap: '0.85rem' }}>
          <div className="form-group">
            <label className="form-label">Blocks</label>
            <input type="number" min={1} required value={form.totalBlocks} onChange={(e) => setForm({ ...form, totalBlocks: Number(e.target.value) })} />
          </div>
          <div className="form-group">
            <label className="form-label">Total Flats</label>
            <input type="number" min={1} required value={form.totalFlats} onChange={(e) => setForm({ ...form, totalFlats: Number(e.target.value) })} />
          </div>
          <div className="form-group">
            <label className="form-label">Residents</label>
            <input type="number" min={1} required value={form.residentCount} onChange={(e) => setForm({ ...form, residentCount: Number(e.target.value) })} />
          </div>
          <div className="form-group">
            <label className="form-label">Monthly Charge / Flat (₹)</label>
            <input type="number" min={0} step="10" required value={form.monthlyWaterChargePerFlat} onChange={(e) => setForm({ ...form, monthlyWaterChargePerFlat: Number(e.target.value) })} />
          </div>
        </div>
        <button type="submit" className="btn btn-primary" disabled={saving}>
          {saving ? 'Saving...' : selectedApartment ? 'Save Apartment Details' : 'Register Apartment'}
        </button>
      </form>
    </div>
  );
}
