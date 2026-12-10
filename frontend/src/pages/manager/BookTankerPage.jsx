import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { bookingApi } from '../../services/aquashareService';
import { useManagerApartment } from './useManagerApartment';
import SupplierCard from '../../components/common/SupplierCard';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, getErrorMessage } from '../../utils/formatters';

export default function BookTankerPage({ emergency = false }) {
  const { selectedApartment, loading: aptLoading } = useManagerApartment();
  const navigate = useNavigate();
  const [requiredLitres, setRequiredLitres] = useState(5000);
  const [scheduledTime, setScheduledTime] = useState(() => {
    const d = new Date(Date.now() + (emergency ? 2 : 4) * 3600 * 1000);
    return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
  });
  const [notes, setNotes] = useState('');
  const [recs, setRecs] = useState([]);
  const [selectedRec, setSelectedRec] = useState(null);
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const searchRecommendations = useCallback(async () => {
    if (!selectedApartment) return;
    setLoading(true);
    try {
      const list = await bookingApi.getRecommendations({
        apartmentId: selectedApartment.id,
        requiredLitres,
        scheduledTime: new Date(scheduledTime).toISOString(),
        emergency,
      });
      setRecs(list);
      setSelectedRec(list[0] || null);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [selectedApartment, requiredLitres, scheduledTime, emergency]);

  useEffect(() => {
    searchRecommendations();
  }, [searchRecommendations]);

  const handleBook = async () => {
    if (!selectedRec) return;
    setSubmitting(true);
    try {
      const payload = {
        apartmentId: selectedApartment.id,
        supplierId: selectedRec.supplierId,
        tankerId: selectedRec.tankerId,
        requestedQuantityLitres: requiredLitres,
        scheduledDeliveryTime: new Date(scheduledTime).toISOString(),
        notes,
      };
      const created = emergency
        ? await bookingApi.createEmergencyBooking(payload)
        : await bookingApi.createBooking(payload);
      toast.success(`Booking ${created.bookingCode} created! Priority Score: ${created.priorityScore}`);
      navigate('/manager/track-delivery');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  if (aptLoading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">{emergency ? 'Emergency Water Tanker Request' : 'Book Water Tanker'}</h1>
          <p className="page-subtitle">
            {emergency
              ? 'High-priority emergency allocation using shortage severity, affected residents, and Haversine distance'
              : 'Smart tanker recommendations ranked by delivery time, distance, price, rating, and capacity fit'}
          </p>
        </div>
      </div>

      <div className="card" style={{ marginBottom: '1.25rem' }}>
        <div className="grid grid-3" style={{ gap: '0.85rem', alignItems: 'end' }}>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">Required Capacity (Litres)</label>
            <select value={requiredLitres} onChange={(e) => setRequiredLitres(Number(e.target.value))}>
              {[2000, 5000, 10000, 15000, 20000].map((v) => (
                <option key={v} value={v}>{v.toLocaleString('en-IN')} Litres</option>
              ))}
            </select>
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">Preferred Delivery Date & Time</label>
            <input type="datetime-local" value={scheduledTime} onChange={(e) => setScheduledTime(e.target.value)} />
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">Delivery Notes</label>
            <input value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="Gate number / sump location" />
          </div>
        </div>
      </div>

      {loading ? (
        <LoadingSpinner label="Running Haversine smart tanker allocation..." />
      ) : recs.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', padding: '2rem', color: 'var(--text-muted)' }}>
          No available tankers match this capacity and time slot. Try a different time window or capacity.
        </div>
      ) : (
        <>
          <div className="grid grid-3" style={{ marginBottom: '1.25rem' }}>
            {recs.map((r) => (
              <SupplierCard
                key={`${r.supplierId}-${r.tankerId}`}
                rec={r}
                selected={selectedRec?.tankerId === r.tankerId}
                onSelect={setSelectedRec}
              />
            ))}
          </div>

          {selectedRec && (
            <div className="card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
              <div>
                <div style={{ fontWeight: 700 }}>
                  Selected: {selectedRec.businessName} ({selectedRec.tankerRegistration})
                </div>
                <div style={{ fontSize: '0.86rem', color: 'var(--text-muted)' }}>
                  {selectedRec.recommendationReason} · Total: <strong>{formatCurrency(selectedRec.tripPrice)}</strong>
                </div>
              </div>
              <button
                type="button"
                className={`btn ${emergency ? 'btn-danger' : 'btn-primary'}`}
                onClick={handleBook}
                disabled={submitting}
              >
                {submitting ? 'Submitting...' : emergency ? 'Confirm Emergency Booking' : 'Confirm Tanker Booking'}
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
