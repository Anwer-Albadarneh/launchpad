import { useState } from 'react';
import '../styles/StarRating.css';

export default function StarRating({ rating, onRate, interactive = true }) {
  const [hover, setHover] = useState(0);
  const displayRating = hover || rating || 0;

  return (
    <div className="star-rating">
      {[1, 2, 3, 4, 5].map((star) => (
        <span
          key={star}
          className={`star ${star <= displayRating ? 'star-filled' : 'star-empty'} ${interactive ? 'star-interactive' : ''}`}
          onClick={() => interactive && onRate && onRate(star)}
          onMouseEnter={() => interactive && setHover(star)}
          onMouseLeave={() => interactive && setHover(0)}
        >
          &#9733;
        </span>
      ))}
      {rating != null && (
        <span className="star-value">{rating.toFixed(1)}</span>
      )}
    </div>
  );
}
