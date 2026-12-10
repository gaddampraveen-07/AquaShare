import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { ShieldCheck } from 'lucide-react';
import { driverApi } from '../../services/aquashareService';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatLitres, getErrorMessage } from '../../utils/formatters';

export default function DriverVerificationPage() {
  const [deliveries, setDeliveries] = useState([]);
  const [bookingId, setBookingId] = useState('');
  const [otp, setOtp] = useState('');
  const [actualLitres, setActualLitres] = useState(5000);
  const [discrepancyNotes, setDiscrepancyNotes] = useState('');
  const [proofRef, setProofRef] = useState('');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const list = (await driverApi.getDeliveries()).filter((d) => ['IN_TRANSIT', 'ARRIVED'].includes(d.status));
      setDeliveries(list);
      if (list.length > 0) {
        setBookingId(String(list[0].id));
        setActualLitres(list[0].requestedQuantityLitres);
      }
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  const handleRequestOtp = async () => {
    try {
      const res = await driverApi.generateOtp(Number(bookingId));
      toast.success(res.message);
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handleVerify = async (e) => {
    e.preventDefault();
    try {
      const res = await driverApi.verifyOtp(Number(bookingId), {
        otp,
        actualDeliveredLitres: Number(actualLitres),
        discrepancyNotes,
        proofReference: proofRef,
      });
      setResult(res);
      toast.success(`Delivery verified! Receipt ${res.receiptNumber} generated.`);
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
          <h1 className="page-title">OTP Delivery Verification</h1>
          <p className="page-subtitle">Generate OTP for the apartment manager, then verify delivered quantity</p>
        </div>
      </div>

      {result && (
        <div className="alert-banner alert-info" style={{ marginBottom: '1.25rem' }}>
          <ShieldCheck size={22} />
          <div>
            <strong>Delivery Completed! Receipt: {result.receiptNumber}</strong>
            <div style={{ fontSize: '0.88rem' }}>
              Delivered: {formatLitres(result.actualDeliveredLitres)} · Expense Code: {result.expenseCode} · Updated Tank Total: {formatLitres(result.updatedApartmentWaterLitres)}
            </div>
          </div>
        </div>
      )}

      {deliveries.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)', padding: '2rem' }}>
          No deliveries currently IN_TRANSIT or ARRIVED ready for OTP verification.
        </div>
      ) : (
        <form className="card" style={{ maxWidth: 540 }} onSubmit={handleVerify}>
          <div className="form-group">
            <label className="form-label">Select Arrived Delivery</label>
            <select
              value={bookingId}
              onChange={(e) => {
                setBookingId(e.target.value);
                const found = deliveries.find((d) => String(d.id) === e.target.value);
                if (found) setActualLitres(found.requestedQuantityLitres);
              }}
            >
              {deliveries.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.bookingCode} — {d.apartmentName} ({formatLitres(d.requestedQuantityLitres)} · {formatCurrency(d.totalPrice)})
                </option>
              ))}
            </select>
          </div>

          <div style={{ marginBottom: '1rem' }}>
            <button type="button" className="btn btn-secondary" onClick={handleRequestOtp}>
              Send 6-Digit OTP to Apartment Manager
            </button>
          </div>

          <div className="grid grid-2" style={{ gap: '0.75rem' }}>
            <div className="form-group">
              <label className="form-label">6-Digit OTP (from Manager)</label>
              <input required pattern="^\d{6}$" maxLength={6} value={otp} onChange={(e) => setOtp(e.target.value)} placeholder="123456" />
            </div>
            <div className="form-group">
              <label className="form-label">Actual Delivered Litres</label>
              <input type="number" min={100} required value={actualLitres} onChange={(e) => setActualLitres(e.target.value)} />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Delivery Proof Reference (Optional)</label>
            <input value={proofRef} onChange={(e) => setProofRef(e.target.value)} placeholder="Meter photo / gate log ID" />
          </div>
          <div className="form-group">
            <label className="form-label">Discrepancy / Overflow Notes (Required if exceeding tank headroom)</label>
            <input value={discrepancyNotes} onChange={(e) => setDiscrepancyNotes(e.target.value)} placeholder="Optional remarks" />
          </div>

          <button type="submit" className="btn btn-success" style={{ width: '100%' }}>
            Verify OTP & Complete Delivery
          </button>
        </form>
      )}
    </div>
  );
}
