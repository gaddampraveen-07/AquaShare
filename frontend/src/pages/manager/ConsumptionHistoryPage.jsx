import { useEffect, useState } from 'react';
import { waterApi } from '../../services/aquashareService';
import { useManagerApartment } from './useManagerApartment';
import DataTable from '../../components/common/DataTable';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatDateTime, formatLitres } from '../../utils/formatters';

export default function ConsumptionHistoryPage() {
  const { selectedApartment, loading: aptLoading } = useManagerApartment();
  const [records, setRecords] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!selectedApartment) { setLoading(false); return; }
    setLoading(true);
    waterApi.getConsumption(selectedApartment.id)
      .then(setRecords)
      .finally(() => setLoading(false));
  }, [selectedApartment]);

  if (aptLoading || loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Water Consumption History</h1>
          <p className="page-subtitle">Historical consumption intervals used by the prediction engine</p>
        </div>
      </div>

      <div className="card">
        <DataTable
          data={records}
          columns={[
            { header: 'Period End', accessor: (r) => formatDateTime(r.periodEnd) },
            { header: 'Consumed', render: (r) => <strong>{formatLitres(r.consumedLitres)}</strong>, accessor: 'consumedLitres' },
            { header: 'Hourly Rate', render: (r) => `${formatLitres(r.hourlyRateLitres)}/hr`, accessor: 'hourlyRateLitres' },
            { header: 'Municipal Input', render: (r) => formatLitres(r.municipalInputLitres), accessor: 'municipalInputLitres' },
            { header: 'Tanker Input', render: (r) => formatLitres(r.tankerInputLitres), accessor: 'tankerInputLitres' },
          ]}
        />
      </div>
    </div>
  );
}
