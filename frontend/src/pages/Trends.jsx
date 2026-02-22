import { useTrends } from '../api/hooks';
import { DailyChart, CategoryChart, SourceChart } from '../components/TrendChart';
import '../styles/Trends.css';

export default function Trends() {
  const { daily, categories, sources, loading } = useTrends(30);

  if (loading) {
    return <div className="loading">Loading trends...</div>;
  }

  return (
    <div className="trends">
      <h1>Trends</h1>
      <p className="trends-subtitle">Analytics across all scraped sources</p>

      <DailyChart data={daily} />

      <div className="trends-row">
        <CategoryChart data={categories} />
        <SourceChart data={sources} />
      </div>
    </div>
  );
}
