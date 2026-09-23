// Same-origin by default: Quarkus serves the built UI, and the Vite dev server proxies /weather.
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '';

async function parseErrorMessage(response) {
  try {
    const body = await response.json();
    return body.error ?? `Request failed with status ${response.status}`;
  } catch {
    return `Request failed with status ${response.status}`;
  }
}

export async function fetchWeather(city) {
  const response = await fetch(`${API_BASE_URL}/weather/fetch?city=${encodeURIComponent(city)}`, {
    method: 'POST',
  });
  if (!response.ok) {
    throw new Error(await parseErrorMessage(response));
  }
  return response.json();
}

export async function getReadings(city) {
  const response = await fetch(`${API_BASE_URL}/weather/${encodeURIComponent(city)}`);
  if (!response.ok) {
    throw new Error(await parseErrorMessage(response));
  }
  return response.json();
}

export async function getLatestReading(city) {
  const response = await fetch(`${API_BASE_URL}/weather/${encodeURIComponent(city)}/latest`);
  if (!response.ok) {
    throw new Error(await parseErrorMessage(response));
  }
  return response.json();
}
