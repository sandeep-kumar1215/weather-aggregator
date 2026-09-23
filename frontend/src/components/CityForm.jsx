import { useState } from 'react';

/**
 * One city input driving the three API operations. Pressing Enter submits the
 * form, which fetches fresh weather (the main action).
 */
export default function CityForm({ pending, onFetch, onShowHistory, onShowLatest }) {
  const [city, setCity] = useState('');
  const trimmed = city.trim();
  const disabled = !trimmed || pending !== null;

  function handleSubmit(event) {
    event.preventDefault();
    if (trimmed) {
      onFetch(trimmed);
    }
  }

  return (
    <form onSubmit={handleSubmit} className="city-form">
      <label htmlFor="city-input">City</label>
      <input
        id="city-input"
        type="text"
        value={city}
        onChange={(event) => setCity(event.target.value)}
        placeholder="e.g. Timisoara"
        autoComplete="off"
      />
      <div className="actions">
        <button type="submit" className="primary" disabled={disabled}>
          {pending === 'fetch' ? 'Fetching…' : 'Fetch weather'}
        </button>
        <button type="button" disabled={disabled} onClick={() => onShowHistory(trimmed)}>
          {pending === 'history' ? 'Loading…' : 'Show stored readings'}
        </button>
        <button type="button" disabled={disabled} onClick={() => onShowLatest(trimmed)}>
          {pending === 'latest' ? 'Loading…' : 'Latest reading'}
        </button>
      </div>
    </form>
  );
}
