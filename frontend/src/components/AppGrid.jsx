import AppCard from './AppCard';
import '../styles/AppGrid.css';

export default function AppGrid({ apps, onRated }) {
  if (!apps || apps.length === 0) {
    return (
      <div className="app-grid-empty">
        <p>No apps found. Try adjusting your filters or trigger a scrape.</p>
      </div>
    );
  }

  return (
    <div className="app-grid">
      {apps.map((app) => (
        <AppCard key={app.id} app={app} onRated={onRated} />
      ))}
    </div>
  );
}
