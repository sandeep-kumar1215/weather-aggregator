import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import App from './App.jsx';

function jsonResponse(body, ok = true, status = 200) {
  return Promise.resolve({
    ok,
    status,
    json: () => Promise.resolve(body),
  });
}

const older = {
  id: 1,
  city: 'Timișoara',
  temperatureCelsius: 18.0,
  windSpeedKmh: 9.1,
  weatherDescription: 'Mainly clear',
  fetchedAt: '2026-01-01T10:00:00Z',
};
const newer = {
  id: 2,
  city: 'Timișoara',
  temperatureCelsius: 22.4,
  windSpeedKmh: 14.2,
  weatherDescription: 'Overcast',
  fetchedAt: '2026-01-01T12:00:00Z',
};

async function typeCityAndClick(city, buttonName) {
  const user = userEvent.setup();
  render(<App />);
  await user.type(screen.getByLabelText('City'), city);
  await user.click(screen.getByRole('button', { name: buttonName }));
}

describe('App', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn());
  });

  it('fetches weather, shows it as the latest reading, and lists all stored readings', async () => {
    fetch
      .mockReturnValueOnce(jsonResponse(newer)) // POST /weather/fetch
      .mockReturnValueOnce(jsonResponse([newer, older])); // GET /weather/{city}

    await typeCityAndClick('Timisoara', /fetch weather/i);

    const latest = await screen.findByRole('region', { name: 'Latest reading for Timișoara' });
    expect(within(latest).getByText('22.4 °C')).toBeInTheDocument();
    expect(within(latest).getByText('Overcast')).toBeInTheDocument();

    const history = screen.getByRole('region', { name: 'Readings for Timișoara' });
    const rows = within(history).getAllByRole('row').slice(1); // skip header row
    expect(rows).toHaveLength(2);
    expect(within(rows[0]).getByText('Overcast')).toBeInTheDocument(); // most recent first
    expect(within(rows[1]).getByText('Mainly clear')).toBeInTheDocument();

    expect(fetch).toHaveBeenNthCalledWith(
      1,
      expect.stringContaining('/weather/fetch?city=Timisoara'),
      expect.objectContaining({ method: 'POST' }),
    );
    // The list is requested by the canonical name the backend returned.
    expect(fetch).toHaveBeenNthCalledWith(2, expect.stringContaining(`/weather/${encodeURIComponent('Timișoara')}`));
  });

  it('shows stored readings without fetching new weather', async () => {
    fetch.mockReturnValueOnce(jsonResponse([newer, older]));

    await typeCityAndClick('timisoara', /show stored readings/i);

    const history = await screen.findByRole('region', { name: 'Readings for Timișoara' });
    expect(within(history).getAllByRole('row')).toHaveLength(3);
    expect(fetch).toHaveBeenCalledTimes(1);
    expect(fetch).toHaveBeenCalledWith(expect.stringMatching(/\/weather\/timisoara$/));
    expect(screen.queryByRole('region', { name: /latest reading/i })).not.toBeInTheDocument();
  });

  it('says so when a city has no stored readings', async () => {
    fetch.mockReturnValueOnce(jsonResponse([]));

    await typeCityAndClick('Oslo', /show stored readings/i);

    expect(await screen.findByText(/No readings stored for Oslo yet/)).toBeInTheDocument();
  });

  it('shows only the latest reading', async () => {
    fetch.mockReturnValueOnce(jsonResponse(newer));

    await typeCityAndClick('Timisoara', /latest reading/i);

    const latest = await screen.findByRole('region', { name: 'Latest reading for Timișoara' });
    expect(within(latest).getByText('Overcast')).toBeInTheDocument();
    expect(fetch).toHaveBeenCalledWith(expect.stringMatching(/\/weather\/Timisoara\/latest$/));
    expect(screen.queryByRole('table')).not.toBeInTheDocument();
  });

  it('shows the API error when there is no latest reading', async () => {
    fetch.mockReturnValueOnce(jsonResponse({ error: 'No readings stored for city: Oslo' }, false, 404));

    await typeCityAndClick('Oslo', /latest reading/i);

    await waitFor(() => {
      expect(screen.getByRole('alert')).toHaveTextContent('No readings stored for city: Oslo');
    });
  });

  it('shows an error message when the city cannot be resolved', async () => {
    fetch.mockReturnValueOnce(jsonResponse({ error: 'City not found: Nowhereville' }, false, 404));

    await typeCityAndClick('Nowhereville', /fetch weather/i);

    await waitFor(() => {
      expect(screen.getByRole('alert')).toHaveTextContent('City not found: Nowhereville');
    });
    expect(screen.queryByRole('region')).not.toBeInTheDocument();
  });

  it('disables every action while the input is empty', () => {
    render(<App />);
    for (const name of [/fetch weather/i, /show stored readings/i, /latest reading/i]) {
      expect(screen.getByRole('button', { name })).toBeDisabled();
    }
  });
});
