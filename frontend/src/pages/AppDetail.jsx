import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { fetchAppById, rateApp } from '../api/client';
import StarRating from '../components/StarRating';
import '../styles/AppDetail.css';

export default function AppDetail() {
  const { id } = useParams();
  const [app, setApp] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    setLoading(true);
    fetchAppById(id)
      .then(setApp)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [id]);

  async function handleRate(score) {
    try {
      await rateApp(id, score);
      setApp((prev) => ({ ...prev, averageRating: score }));
    } catch (err) {
      console.error('Failed to rate:', err);
    }
  }

  if (loading) return <div className="loading">Loading...</div>;
  if (error) return <div className="error">Error: {error}</div>;
  if (!app) return <div className="error">App not found</div>;

  return (
    <div className="app-detail">
      <Link to="/" className="back-link">&larr; Back to Dashboard</Link>

      <div className="app-detail-card">
        <h1>{app.name}</h1>

        <div className="app-detail-badges">
          {app.sourceName && <span className="badge">{app.sourceName}</span>}
          {app.categoryName && <span className="badge badge-category">{app.categoryName}</span>}
        </div>

        <p className="app-detail-description">{app.description}</p>

        <div className="app-detail-info">
          <div className="app-detail-row">
            <span className="label">Launch Date:</span>
            <span>{app.launchDate}</span>
          </div>
          <div className="app-detail-row">
            <span className="label">Source Upvotes:</span>
            <span>&#9650; {app.upvotesFromSource || 0}</span>
          </div>
          <div className="app-detail-row">
            <span className="label">Your Rating:</span>
            <StarRating rating={app.averageRating} onRate={handleRate} />
          </div>
        </div>

        {app.url && (
          <a href={app.url} target="_blank" rel="noopener noreferrer" className="app-detail-visit">
            Visit App &#8599;
          </a>
        )}
      </div>
    </div>
  );
}
