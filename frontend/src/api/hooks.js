import { useState, useEffect, useCallback } from 'react';
import { fetchApps, fetchDailyTrends, fetchCategoryTrends, fetchSourceTrends } from './client';

export function useApps(filters) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const load = useCallback(() => {
    setLoading(true);
    setError(null);
    fetchApps(filters)
      .then(setData)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [JSON.stringify(filters)]);

  useEffect(() => {
    load();
  }, [load]);

  return { data, loading, error, reload: load };
}

export function useTrends(days = 30) {
  const [daily, setDaily] = useState(null);
  const [categories, setCategories] = useState(null);
  const [sources, setSources] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    Promise.all([
      fetchDailyTrends(days),
      fetchCategoryTrends(),
      fetchSourceTrends(),
    ])
      .then(([d, c, s]) => {
        setDaily(d);
        setCategories(c);
        setSources(s);
      })
      .finally(() => setLoading(false));
  }, [days]);

  return { daily, categories, sources, loading };
}
