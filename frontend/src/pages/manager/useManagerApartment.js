import { useCallback, useEffect, useState } from 'react';
import { apartmentApi } from '../../services/aquashareService';
import { getErrorMessage } from '../../utils/formatters';

export function useManagerApartment() {
  const [apartments, setApartments] = useState([]);
  const [selectedApartment, setSelectedApartment] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const list = await apartmentApi.getMyApartments();
      setApartments(list);
      setSelectedApartment((prev) => (prev ? list.find((a) => a.id === prev.id) || list[0] : list[0]) || null);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  return { apartments, selectedApartment, setSelectedApartment, loading, error, reload: load };
}
