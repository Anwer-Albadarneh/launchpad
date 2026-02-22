import { useState } from 'react';
import '../styles/FilterBar.css';

const CATEGORIES = [
  { label: 'All Categories', value: '' },
  { label: 'AI', value: '1' },
  { label: 'SaaS', value: '2' },
  { label: 'Developer Tools', value: '3' },
  { label: 'Productivity', value: '4' },
  { label: 'Marketing', value: '5' },
  { label: 'Finance', value: '6' },
  { label: 'Health', value: '7' },
  { label: 'Education', value: '8' },
  { label: 'Social', value: '9' },
  { label: 'Other', value: '10' },
];

const SOURCES = [
  { label: 'All Sources', value: '' },
  { label: 'Hacker News', value: '1' },
  { label: 'Product Hunt', value: '2' },
  { label: 'IndieHackers', value: '3' },
];

const SORT_OPTIONS = [
  { label: 'Launch Date', value: 'launchDate' },
  { label: 'Name', value: 'name' },
  { label: 'Upvotes', value: 'upvotesFromSource' },
];

export default function FilterBar({ filters, onFilterChange }) {
  const [searchInput, setSearchInput] = useState(filters.search || '');

  function handleSearchSubmit(e) {
    e.preventDefault();
    onFilterChange({ ...filters, search: searchInput, page: 0 });
  }

  function handleChange(key, value) {
    onFilterChange({ ...filters, [key]: value || undefined, page: 0 });
  }

  function handleClear() {
    setSearchInput('');
    onFilterChange({ page: 0, size: 20, sort: 'launchDate', direction: 'desc' });
  }

  return (
    <div className="filter-bar">
      <form className="filter-search" onSubmit={handleSearchSubmit}>
        <input
          type="text"
          placeholder="Search apps..."
          value={searchInput}
          onChange={(e) => setSearchInput(e.target.value)}
          className="filter-input"
        />
        <button type="submit" className="filter-btn">Search</button>
      </form>

      <div className="filter-selects">
        <select
          value={filters.categoryId || ''}
          onChange={(e) => handleChange('categoryId', e.target.value)}
          className="filter-select"
        >
          {CATEGORIES.map((c) => (
            <option key={c.value} value={c.value}>{c.label}</option>
          ))}
        </select>

        <select
          value={filters.sourceId || ''}
          onChange={(e) => handleChange('sourceId', e.target.value)}
          className="filter-select"
        >
          {SOURCES.map((s) => (
            <option key={s.value} value={s.value}>{s.label}</option>
          ))}
        </select>

        <select
          value={filters.sort || 'launchDate'}
          onChange={(e) => handleChange('sort', e.target.value)}
          className="filter-select"
        >
          {SORT_OPTIONS.map((s) => (
            <option key={s.value} value={s.value}>{s.label}</option>
          ))}
        </select>

        <select
          value={filters.direction || 'desc'}
          onChange={(e) => handleChange('direction', e.target.value)}
          className="filter-select"
        >
          <option value="desc">Newest First</option>
          <option value="asc">Oldest First</option>
        </select>

        <input
          type="date"
          value={filters.dateFrom || ''}
          onChange={(e) => handleChange('dateFrom', e.target.value)}
          className="filter-input filter-date"
          placeholder="From"
        />
        <input
          type="date"
          value={filters.dateTo || ''}
          onChange={(e) => handleChange('dateTo', e.target.value)}
          className="filter-input filter-date"
          placeholder="To"
        />

        <button onClick={handleClear} className="filter-btn filter-btn-clear">Clear</button>
      </div>
    </div>
  );
}
