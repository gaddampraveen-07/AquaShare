import { useEffect, useState } from 'react';
import { residentApi } from '../../services/aquashareService';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import PredictionCard from '../../components/common/PredictionCard';
import WaterLevelCard from '../../components/common/WaterLevelCard';

export default function ResidentWaterPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    residentApi.getDashboard().then(setData).finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;
  const ws = data?.waterSummary;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Apartment Water Availability</h1>
          <p className="page-subtitle">Live tank levels and estimated depletion schedule</p>
        </div>
      </div>
      <div style={{ marginBottom: '1.25rem' }}>
        <PredictionCard prediction={ws?.latestPrediction} />
      </div>
      <div className="grid grid-3">
        {(ws?.tanks || []).map((t) => <WaterLevelCard key={t.id} tank={t} />)}
      </div>
    </div>
  );
}
