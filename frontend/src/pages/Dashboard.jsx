import { useState } from 'react';
import { useApps } from '../api/hooks';
import { triggerScrape } from '../api/client';
import FilterBar from '../components/FilterBar';
import AppGrid from '../components/AppGrid';
import Pagination from '../components/Pagination';
import '../styles/Dashboard.css';

const DEFAULT_FILTERS = {
  page: 0,
  size: 20,
  sort: 'launchDate',
  direction: 'desc',
};

export default function Dashboard() {
  const [filters, setFilters] = useState(DEFAULT_FILTERS);
  const { data, loading, error, reload } = useApps(filters);
  const [scraping, setScraping] = useState(false);

  async function handleScrape() {
    setScraping(true);
    try {
      const result = await triggerScrape();
      alert(result.result);
      reload();
    } catch (err) {
      alert('Scrape failed: ' + err.message);
    } finally {
      setScraping(false);
    }
  }

  function handlePageChange(newPage) {
    setFilters((prev) => ({ ...prev, page: newPage }));
  }

  return (
    <div className="dashboard">
      <div className="dashboard-header">
        <div>
          <h1>Dashboard</h1>
          <p className="dashboard-subtitle">Discover newly launched apps and startups</p>
        </div>
        <button
          className="scrape-btn"
          onClick={handleScrape}
          disabled={scraping}
        >
          {scraping ? 'Scraping...' : 'Scrape Now'}
        </button>
      </div>

      <FilterBar filters={filters} onFilterChange={setFilters} />

      {loading && <div className="loading">Loading apps...</div>}
      {error && <div className="error">Error: {error}</div>}

      {data && (
        <>
          <div className="dashboard-stats">
            <span>{data.totalElements} apps found</span>
          </div>
          <AppGrid apps={data.content} onRated={reload} />
          <Pagination
            page={data.number}
            totalPages={data.totalPages}
            onPageChange={handlePageChange}
          />
        </>
      )}
    </div>
  );
}
