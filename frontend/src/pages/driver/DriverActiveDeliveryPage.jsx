import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import toast from 'react-hot-toast';
import { MapPin, Navigation } from 'lucide-react';
import { driverApi } from '../../services/aquashareService';
import DeliveryTimeline from '../../components/common/DeliveryTimeline';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatLitres, getErrorMessage } from '../../utils/formatters';

export default function DriverActiveDeliveryPage() {
  const [deliveries, setDeliveries] = useState([]);
  const [selectedId, setSelectedId] = useState('');
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const list = (await driverApi.getDeliveries()).filter(
        (d) => !['DELIVERED', 'CANCELLED', 'REJECTED', 'DELIVERY_FAILED'].includes(d.status)
      );
      setDeliveries(list);
      if (list.length > 0 && !selectedId) setSelectedId(String(list[0].id));
    } finally {
      setLoading(false);
    }
  }, [selectedId]);

  useEffect(() => { load(); }, [load]);

  const active = deliveries.find((d) => String(d.id) === String(selectedId)) || deliveries[0];

  const handleTransition = async (status) => {
    try {
      await driverApi.updateStatus(active.id, { status, remarks: `Driver transition to ${status}` });
      toast.success(`Status updated to ${status}`);
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const shareRealGps = () => {
    if (!navigator.geolocation) {
      toast.error('Browser geolocation is unavailable; use Simulated Location instead.');
      return;
    }
    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        try {
          await driverApi.updateLocation(active.id, {
            latitude: pos.coords.latitude,
            longitude: pos.coords.longitude,
            locationSource: 'GPS',
          });
          toast.success('Live GPS location shared!');
          load();
        } catch (err) {
          toast.error(getErrorMessage(err));
        }
      },
      () => toast.error('Location permission denied by browser')
    );
  };

  const shareSimulated = async () => {
    try {
      await driverApi.updateLocation(active.id, {
        latitude: 17.4345 + (Math.random() - 0.5) * 0.004,
        longitude: 78.4045 + (Math.random() - 0.5) * 0.004,
        locationSource: 'SIMULATED',
      });
      toast.success('Simulated demo coordinates sent (labeled SIMULATED)');
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  if (!active) {
    return (
      <div className="card" style={{ textAlign: 'center', padding: '2.5rem' }}>
        <h3>No Active Delivery</h3>
        <p style={{ color: 'var(--text-muted)' }}>Wait for your supplier to assign a booking.</p>
      </div>
    );
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Active Delivery — {active.bookingCode}</h1>
          <p className="page-subtitle">{active.apartmentName} · {active.deliveryAddress}</p>
        </div>
        {deliveries.length > 1 && (
          <select style={{ maxWidth: 240 }} value={active.id} onChange={(e) => setSelectedId(e.target.value)}>
            {deliveries.map((d) => <option key={d.id} value={d.id}>{d.bookingCode} — {d.apartmentName}</option>)}
          </select>
        )}
      </div>

      <div className="grid grid-2">
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.85rem' }}>
          <div className="card-title">Delivery Controls</div>
          <div><strong>Apartment:</strong> {active.apartmentName}</div>
          <div><strong>Address:</strong> {active.deliveryAddress}</div>
          <div><strong>Contact Phone:</strong> {active.contactPhone}</div>
          <div><strong>Requested Quantity:</strong> {formatLitres(active.requestedQuantityLitres)}</div>

          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
            {active.status === 'DRIVER_ASSIGNED' && (
              <button type="button" className="btn btn-primary" onClick={() => handleTransition('DISPATCHED')}>Mark Dispatched</button>
            )}
            {active.status === 'DISPATCHED' && (
              <button type="button" className="btn btn-primary" onClick={() => handleTransition('IN_TRANSIT')}>Mark In Transit</button>
            )}
            {active.status === 'IN_TRANSIT' && (
              <button type="button" className="btn btn-success" onClick={() => handleTransition('ARRIVED')}>Mark Arrived</button>
            )}
            {active.status === 'ARRIVED' && (
              <Link to="/driver/verify" className="btn btn-primary">Proceed to OTP Verification →</Link>
            )}
          </div>

          <div style={{ borderTop: '1px solid var(--border)', paddingTop: '0.85rem' }}>
            <div style={{ fontWeight: 600, fontSize: '0.88rem', marginBottom: '0.5rem' }}>
              <MapPin size={14} style={{ verticalAlign: 'middle' }} /> Location Sharing
            </div>
            <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
              <button type="button" className="btn btn-secondary btn-sm" onClick={shareRealGps}>
                <Navigation size={14} /> Share Real GPS (Browser Permission)
              </button>
              <button type="button" className="btn btn-secondary btn-sm" onClick={shareSimulated}>
                Send Simulated Demo Location
              </button>
            </div>
            {active.driverLatitude && (
              <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginTop: '0.5rem' }}>
                Current ({active.driverLocationSource}): {active.driverLatitude}, {active.driverLongitude}
              </div>
            )}
          </div>
        </div>

        <div className="card">
          <div className="card-title">Status Timeline</div>
          <DeliveryTimeline currentStatus={active.status} history={active.statusHistory} />
        </div>
      </div>
    </div>
  );
}
