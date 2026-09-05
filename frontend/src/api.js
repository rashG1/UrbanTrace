// One place that knows how to reach the backend. Every call returns parsed JSON,
// or throws an Error carrying the server's own message so the UI can show it.
const BASE = '/api';

async function call(path, options = {}) {
  let response;
  try {
    response = await fetch(BASE + path, {
      headers: { 'Content-Type': 'application/json' },
      ...options,
    });
  } catch {
    throw new Error('Cannot reach the backend. Is it running on http://localhost:8080 ?');
  }

  const raw = await response.text();
  if (!response.ok) {
    // Spring returns a JSON error body; fall back to raw text when it does not.
    let detail = raw;
    try {
      const parsed = JSON.parse(raw);
      detail = parsed.message || parsed.error || raw;
    } catch { /* keep raw */ }
    throw new Error(detail || `Request failed (${response.status})`);
  }
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch {
    return raw; // some endpoints answer with a plain string
  }
}

const post = (path, body) =>
  call(path, { method: 'POST', body: body === undefined ? undefined : JSON.stringify(body) });

export const api = {
  cityMap: () => call('/city/map'),

  simulationStatus: () => call('/simulation/status'),
  startSimulation: (minutes) => post(`/simulation/start${minutes ? `?minutes=${minutes}` : ''}`),
  stopSimulation: () => post('/simulation/stop'),

  vehicles: () => call('/vehicles'),
  vehicle: (id) => call(`/vehicles/${encodeURIComponent(id)}`),
  blockVehicle: (id, reason) => post(`/vehicles/${encodeURIComponent(id)}/block`, { reason }),
  unblockVehicle: (id) => post(`/vehicles/${encodeURIComponent(id)}/unblock`),
  sendDeviceMessage: (message) => post('/vehicles/device-message', message),

  flowerStatus: (id) => call(`/flowers/${encodeURIComponent(id)}`),
  flowerDetections: (id) => call(`/flowers/${encodeURIComponent(id)}/detections`),

  createStem: (stemId, flowerIds) => post('/stems/create', { stemId, flowerIds }),
  stemStatus: (id) => call(`/stems/${encodeURIComponent(id)}/status`),
  stemPresence: (id) => call(`/stems/${encodeURIComponent(id)}/flowers/presence`),
};

export const VEHICLE_TYPES = ['CAR', 'VAN', 'BIKE', 'EMERGENCY', 'INTRUDER'];
