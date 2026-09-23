export const formatTemperature = (celsius) => `${celsius} °C`;
export const formatWind = (kmh) => `${kmh} km/h`;
export const formatTime = (iso) => new Date(iso).toLocaleString();
