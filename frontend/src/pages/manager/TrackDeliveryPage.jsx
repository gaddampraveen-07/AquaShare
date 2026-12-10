import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { Printer, ShieldCheck, Star } from 'lucide-react';
import { bookingApi, driverApi } from '../../services/aquashareService';
import { useManagerApartment } from './useManagerApartment';
import BookingCard from '../../components/common/BookingCard';
import DeliveryTimeline from '../../components/common/DeliveryTimeline';
import ConfirmationModal from '../../components/common/ConfirmationModal';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatDateTime, formatLitres, getErrorMessage } from '../../utils/formatters';

export default function TrackDeliveryPage() {
  const { selectedApartment, loading: aptLoading } = useManagerApartment();
  const [bookings, setBookings] = useState([]);
  const [selected, setSelected] = useState(null);
  const [otpPreview, setOtpPreview] = useState(null);
  const [cancelTarget, setCancelTarget] = useState(null);
  const [receiptTarget, setReceiptTarget] = useState(null);
  const [feedbackTarget, setFeedbackTarget] = useState(null);
  const [rating, setRating] = useState(5);
  const [comments, setComments] = useState('');
  const [loading, setLoading] = useState(true);

  const loadBookings = useCallback(async () => {
    if (!selectedApartment) { setLoading(false); return; }
    setLoading(true);
    try {
      const page = await bookingApi.getBookings({ apartmentId: selectedApartment.id, size: 30 });
      const list = page.content || [];
      setBookings(list);
      setSelected((prev) => (prev ? list.find((b) => b.id === prev.id) || list[0] : list[0]) || null);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [selectedApartment]);

  useEffect(() => { loadBookings(); }, [loadBookings]);

  const handleGenerateOtp = async (booking) => {
    try {
      const res = await driverApi.generateOtp(booking.id);
      setOtpPreview(res);
      toast.success('6-digit Delivery OTP generated!');
      loadBookings();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handleCancel = async () => {
    try {
      await bookingApi.cancelBooking(cancelTarget.id, 'Cancelled by apartment manager');
      toast.success('Booking cancelled');
      setCancelTarget(null);
      loadBookings();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handleFeedbackSubmit = async (e) => {
    e.preventDefault();
    try {
      await bookingApi.submitFeedback({ bookingId: feedbackTarget.id, rating, comments });
      toast.success('Feedback submitted');
      setFeedbackTarget(null);
      setComments('');
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (aptLoading || loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Track Deliveries & Receipts</h1>
          <p className="page-subtitle">Monitor booking lifecycle, generate delivery OTPs, and download receipts</p>
        </div>
      </div>

      {otpPreview && (
        <div className="alert-banner alert-info">
          <ShieldCheck size={22} />
          <div style={{ flex: 1 }}>
            <strong>Delivery OTP for {otpPreview.bookingCode}: {otpPreview.otp}</strong>
            <div style={{ fontSize: '0.85rem' }}>
              Share this 6-digit OTP with the driver only after verifying delivered water quantity. Expires at {formatDateTime(otpPreview.expiresAt)}.
            </div>
          </div>
          <button type="button" className="btn btn-sm btn-secondary" onClick={() => setOtpPreview(null)}>Dismiss</button>
        </div>
      )}

      <div className="grid grid-2" style={{ alignItems: 'start' }}>
        <div style={{ display: 'flex', flexDirection: 'column', gap: '0.9rem' }}>
          {bookings.length === 0 ? (
            <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>No tanker bookings yet.</div>
          ) : (
            bookings.map((b) => (
              <BookingCard
                key={b.id}
                booking={b}
                actions={
                  <>
                    <button type="button" className="btn btn-sm btn-secondary" onClick={() => setSelected(b)}>Timeline</button>
                    {(b.status === 'IN_TRANSIT' || b.status === 'ARRIVED') && (
                      <button type="button" className="btn btn-sm btn-primary" onClick={() => handleGenerateOtp(b)}>
                        <ShieldCheck size={14} /> Get OTP
                      </button>
                    )}
                    {['PENDING', 'ACCEPTED', 'DRIVER_ASSIGNED'].includes(b.status) && (
                      <button type="button" className="btn btn-sm btn-danger" onClick={() => setCancelTarget(b)}>Cancel</button>
                    )}
                    {b.status === 'DELIVERED' && (
                      <>
                        <button type="button" className="btn btn-sm btn-secondary" onClick={() => setReceiptTarget(b)}>
                          <Printer size={14} /> Receipt
                        </button>
                        <button type="button" className="btn btn-sm btn-primary" onClick={() => setFeedbackTarget(b)}>
                          <Star size={14} /> Rate
                        </button>
                      </>
                    )}
                  </>
                }
              />
            ))
          )}
        </div>

        {selected && (
          <div className="card" style={{ position: 'sticky', top: 80 }}>
            <div className="card-title">
              <span>{selected.bookingCode} Lifecycle</span>
              <span className="badge badge-info">{selected.status}</span>
            </div>
            <DeliveryTimeline currentStatus={selected.status} history={selected.statusHistory} />
            {selected.driverLatitude && (
              <div style={{ marginTop: '1rem', padding: '0.75rem', background: 'var(--surface-alt)', borderRadius: 8, fontSize: '0.84rem' }}>
                <div><strong>Driver Location ({selected.driverLocationSource || 'SIMULATED'}):</strong></div>
                <div>Lat: {selected.driverLatitude}, Lng: {selected.driverLongitude}</div>
              </div>
            )}
          </div>
        )}
      </div>

      <ConfirmationModal
        open={Boolean(cancelTarget)}
        title="Cancel Tanker Booking?"
        message={`Are you sure you want to cancel booking ${cancelTarget?.bookingCode}?`}
        confirmLabel="Cancel Booking"
        confirmVariant="btn-danger"
        onConfirm={handleCancel}
        onCancel={() => setCancelTarget(null)}
      />

      {receiptTarget && (
        <div className="modal-backdrop">
          <div className="modal-panel">
            <h2 style={{ color: 'var(--primary)', marginBottom: '0.25rem' }}>AquaShare Delivery Receipt</h2>
            <p style={{ fontSize: '0.84rem', color: 'var(--text-muted)', marginBottom: '1rem' }}>
              Receipt No: <strong>{receiptTarget.receiptNumber || `RCPT-${receiptTarget.bookingCode}`}</strong>
            </p>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.45rem', fontSize: '0.9rem', borderTop: '1px solid var(--border)', borderBottom: '1px solid var(--border)', padding: '0.85rem 0' }}>
              <div><strong>Booking Code:</strong> {receiptTarget.bookingCode}</div>
              <div><strong>Apartment:</strong> {receiptTarget.apartmentName}</div>
              <div><strong>Supplier:</strong> {receiptTarget.supplierName} ({receiptTarget.tankerRegistration})</div>
              <div><strong>Driver:</strong> {receiptTarget.driverName || '—'}</div>
              <div><strong>Delivered Quantity:</strong> {formatLitres(receiptTarget.actualDeliveredLitres || receiptTarget.requestedQuantityLitres)}</div>
              <div><strong>Amount Paid:</strong> {formatCurrency(receiptTarget.totalPrice)} ({receiptTarget.paymentStatus})</div>
              <div><strong>Delivered At:</strong> {formatDateTime(receiptTarget.deliveredAt)}</div>
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem', marginTop: '1rem' }} className="no-print">
              <button type="button" className="btn btn-secondary" onClick={() => setReceiptTarget(null)}>Close</button>
              <button type="button" className="btn btn-primary" onClick={() => window.print()}>Print / Save PDF</button>
            </div>
          </div>
        </div>
      )}

      {feedbackTarget && (
        <div className="modal-backdrop">
          <form className="modal-panel" onSubmit={handleFeedbackSubmit}>
            <h3 style={{ marginBottom: '0.8rem' }}>Rate {feedbackTarget.supplierName}</h3>
            <div className="form-group">
              <label className="form-label">Rating (1–5)</label>
              <select value={rating} onChange={(e) => setRating(Number(e.target.value))}>
                {[5, 4, 3, 2, 1].map((r) => <option key={r} value={r}>{r} Stars</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Comments</label>
              <textarea rows={3} value={comments} onChange={(e) => setComments(e.target.value)} placeholder="Punctual delivery, clean tanker..." />
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem' }}>
              <button type="button" className="btn btn-secondary" onClick={() => setFeedbackTarget(null)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Submit Feedback</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
