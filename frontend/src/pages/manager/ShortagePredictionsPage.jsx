import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { RefreshCw } from 'lucide-react';
import { waterApi } from '../../services/aquashareService';
import { useManagerApartment } from './useManagerApartment';
import PredictionCard from '../../components/common/PredictionCard';
import DataTable from '../../components/common/DataTable';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatDateTime, formatHours, formatLitres, getErrorMessage, getRiskBadgeClass } from '../../utils/formatters';

export default function ShortagePredictionsPage() {
  const { selectedApartment, loading: aptLoading } = useManagerApartment();
  const [latest, setLatest] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    if (!selectedApartment) { setLoading(false); return; }
    setLoading(true);
    try {
      const [p, h] = await Promise.all([
        waterApi.getPrediction(selectedApartment.id),
        waterApi.getPredictionHistory(selectedApartment.id),
      ]);
      setLatest(p);
      setHistory(h);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [selectedApartment]);

  useEffect(() => { load(); }, [load]);

  if (aptLoading || loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Shortage Prediction Engine</h1>
          <p className="page-subtitle">Weighted moving average depletion estimates (recalculated every 15 minutes)</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={load}>
          <RefreshCw size={16} /> Recalculate Now
        </button>
      </div>

      <div style={{ marginBottom: '1.25rem' }}>
        <PredictionCard prediction={latest} />
      </div>

      <div className="card">
        <div className="card-title">Prediction History</div>
        <DataTable
          data={history}
          columns={[
            { header: 'Timestamp', accessor: (r) => formatDateTime(r.predictedAt) },
            { header: 'Remaining', render: (r) => formatLitres(r.remainingWaterLitres), accessor: 'remainingWaterLitres' },
            { header: 'Rate', render: (r) => `${formatLitres(r.avgHourlyConsumption)}/hr`, accessor: 'avgHourlyConsumption' },
            { header: 'Est. Hours Left', render: (r) => formatHours(r.estimatedHoursRemaining), accessor: 'estimatedHoursRemaining' },
            { header: 'Risk', render: (r) => <span className={`badge ${getRiskBadgeClass(r.riskLevel)}`}>{r.riskLevel}</span>, accessor: 'riskLevel' },
            { header: 'Confidence', accessor: 'confidenceIndicator' },
          ]}
        />
      </div>
    </div>
  );
}
