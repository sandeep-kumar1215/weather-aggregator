import { formatTemperature, formatTime, formatWind } from './format.js';

/** All stored readings for a city, as returned by the API (most recent first). */
export default function ReadingsTable({ city, readings }) {
  return (
    <section className="card" aria-labelledby="readings-heading">
      <h2 id="readings-heading">Readings for {city}</h2>
      {readings.length === 0 ? (
        <p className="muted">No readings stored for {city} yet. Use "Fetch weather" to add one.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th scope="col">Fetched at</th>
              <th scope="col">Temperature</th>
              <th scope="col">Wind</th>
              <th scope="col">Conditions</th>
            </tr>
          </thead>
          <tbody>
            {readings.map((reading) => (
              <tr key={reading.id}>
                <td>{formatTime(reading.fetchedAt)}</td>
                <td>{formatTemperature(reading.temperatureCelsius)}</td>
                <td>{formatWind(reading.windSpeedKmh)}</td>
                <td>{reading.weatherDescription}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  );
}
