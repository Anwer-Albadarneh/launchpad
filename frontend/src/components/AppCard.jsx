import { useState } from 'react';
import { Link } from 'react-router-dom';
import { rateApp } from '../api/client';
import StarRating from './StarRating';
import '../styles/AppCard.css';

export default function AppCard({ app, onRated }) {
  const [rating, setRating] = useState(app.averageRating);

  async function handleRate(score) {
    try {
      await rateApp(app.id, score);
      setRating(score);
      if (onRated) onRated();
    } catch (err) {
      console.error('Failed to rate app:', err);
    }
  }

  function getSourceBadgeClass(source) {
    if (!source) return 'badge-default';
    const s = source.toLowerCase();
    if (s.includes('hacker')) return 'badge-hn';
    if (s.includes('product')) return 'badge-ph';
    if (s.includes('indie')) return 'badge-ih';
    return 'badge-default';
  }

  return (
    <div className="app-card">
      <div className="app-card-header">
        <Link to={`/app/${app.id}`} className="app-card-title">
          {app.name}
        </Link>
        <div className="app-card-meta">
          {app.sourceName && (
            <span className={`badge ${getSourceBadgeClass(app.sourceName)}`}>
              {app.sourceName}
            </span>
          )}
          {app.categoryName && (
            <span className="badge badge-category">{app.categoryName}</span>
          )}
        </div>
      </div>

      <p className="app-card-description">
        {app.description && app.description.length > 150
          ? app.description.substring(0, 150) + '...'
          : app.description}
      </p>

      <div className="app-card-footer">
        <div className="app-card-stats">
          <span className="app-card-upvotes" title="Upvotes from source">
            &#9650; {app.upvotesFromSource || 0}
          </span>
          <span className="app-card-date">{app.launchDate}</span>
        </div>

        <StarRating rating={rating} onRate={handleRate} />

        {app.url && (
          <a href={app.url} target="_blank" rel="noopener noreferrer" className="app-card-link">
            Visit &#8599;
          </a>
        )}
      </div>
    </div>
  );
}
