import { useState } from 'react';
import { fetchWeather, getLatestReading, getReadings } from './api.js';
import CityForm from './components/CityForm.jsx';
import LatestReading from './components/LatestReading.jsx';
import ReadingsTable from './components/ReadingsTable.jsx';
import './App.css';

/**
 * One page over the three endpoints:
 *   Fetch weather         -> POST /weather/fetch, then GET /weather/{city}
 *   Show stored readings  -> GET /weather/{city}
 *   Latest reading        -> GET /weather/{city}/latest
 */
export default function App() {
  const [city, setCity] = useState(null); // canonical name shown in headings
  const [latest, setLatest] = useState(null);
  const [readings, setReadings] = useState(null); // null = not requested
  const [error, setError] = useState(null);
  const [pending, setPending] = useState(null); // 'fetch' | 'history' | 'latest' | null

  async function run(action, work) {
    setPending(action);
    setError(null);
    try {
      await work();
    } catch (err) {
      setError(err.message);
      setLatest(null);
      setReadings(null);
    } finally {
      setPending(null);
    }
  }

  const handleFetch = (typedCity) =>
    run('fetch', async () => {
      // List by the canonical name the backend saved ("Timișoara"), not the typed text.
      const saved = await fetchWeather(typedCity);
      const history = await getReadings(saved.city);
      setCity(saved.city);
      setLatest(saved);
      setReadings(history);
    });

  const handleShowHistory = (typedCity) =>
    run('history', async () => {
      const history = await getReadings(typedCity);
      setCity(history[0]?.city ?? typedCity);
      setLatest(null);
      setReadings(history);
    });

  const handleShowLatest = (typedCity) =>
    run('latest', async () => {
      const reading = await getLatestReading(typedCity);
      setCity(reading.city);
      setLatest(reading);
      setReadings(null);
    });

  return (
    <main className="app">
      <header>
        <h1>Weather Aggregator</h1>
        <p className="muted">Current conditions from Open-Meteo, stored on every fetch.</p>
      </header>

      <CityForm
        pending={pending}
        onFetch={handleFetch}
        onShowHistory={handleShowHistory}
        onShowLatest={handleShowLatest}
      />

      {error && (
        <p role="alert" className="error">
          {error}
        </p>
      )}

      {latest && <LatestReading reading={latest} />}
      {readings && <ReadingsTable city={city} readings={readings} />}
    </main>
  );
}
