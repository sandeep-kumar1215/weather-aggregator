import { formatTemperature, formatTime, formatWind } from './format.js';

export default function LatestReading({ reading }) {
  return (
    <section className="card latest" aria-labelledby="latest-heading">
      <h2 id="latest-heading">Latest reading for {reading.city}</h2>
      <p className="latest-temp">{formatTemperature(reading.temperatureCelsius)}</p>
      <p className="latest-desc">{reading.weatherDescription}</p>
      <p className="muted">
        Wind {formatWind(reading.windSpeedKmh)} · fetched {formatTime(reading.fetchedAt)}
      </p>
    </section>
  );
}
