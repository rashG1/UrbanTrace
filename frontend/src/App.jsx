import { useCallback, useEffect, useRef, useState } from 'react';
import { api } from './api';
import { Badge, Button, ErrorBanner, StatusDot, formatTime } from './components/ui';
import SimulationPanel from './components/SimulationPanel';
import VehiclesPanel from './components/VehiclesPanel';
import DevicePanel from './components/DevicePanel';
import FlowersPanel from './components/FlowersPanel';
import StemsPanel from './components/StemsPanel';

const TABS = [
  { id: 'overview', label: 'Overview' },
  { id: 'vehicles', label: 'Vehicles' },
  { id: 'flowers', label: 'Flower nodes' },
  { id: 'stems', label: 'Stems' },
];

const REFRESH_MS = 2000;

export default function App() {
  const [tab, setTab] = useState('overview');
  const [cityMap, setCityMap] = useState(null);
  const [status, setStatus] = useState(null);
  const [vehicles, setVehicles] = useState([]);
  const [online, setOnline] = useState(null); // null = not checked yet
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);
  const [autoRefresh, setAutoRefresh] = useState(true);
  const [lastRefresh, setLastRefresh] = useState(null);
  const [refreshKey, setRefreshKey] = useState(0);
  const inFlight = useRef(false);

  const refresh = useCallback(async () => {
    if (inFlight.current) return; // never stack requests on a slow backend
    inFlight.current = true;
    try {
      const [s, v] = await Promise.all([api.simulationStatus(), api.vehicles()]);
      setStatus(s);
      setVehicles(v ?? []);
      setOnline(true);
      setError(null);
      setLastRefresh(new Date());
    } catch (e) {
      setOnline(false);
      setError(e.message);
    } finally {
      inFlight.current = false;
      setLoading(false);
    }
  }, []);

  // The city map changes rarely, so it is fetched once rather than polled.
  useEffect(() => {
    api.cityMap().then(setCityMap).catch(() => setCityMap(null));
  }, [online]);

  useEffect(() => { refresh(); }, [refresh]);

  useEffect(() => {
    if (!autoRefresh) return undefined;
    const t = setInterval(refresh, REFRESH_MS);
    return () => clearInterval(t);
  }, [autoRefresh, refresh]);

  const manualRefresh = () => { setRefreshKey((k) => k + 1); refresh(); };

  const blocked = vehicles.filter((v) => v.status === 'BLOCKED').length;
  const intruders = vehicles.filter((v) => v.type === 'INTRUDER').length;

  return (
    <div className="app">
      <header className="masthead">
        <div className="brand">
          <h1>4&nbsp;Petals&nbsp;Bloom</h1>
          <p>City control room</p>
        </div>

        {/* System status is visible from every screen, never hidden behind a tab. */}
        <div className="masthead-status" aria-live="polite">
          <span className="stat">
            <StatusDot on={online === true} labelOn="Backend online" labelOff={online === null ? 'Connecting…' : 'Backend offline'} />
          </span>
          <span className="stat">
            <StatusDot on={Boolean(status?.running)} labelOn="Simulation running" labelOff="Simulation stopped" />
          </span>
          <span className="stat"><b>{vehicles.length}</b> vehicles</span>
          {blocked > 0 && <Badge tone="danger">{blocked} blocked</Badge>}
          {intruders > 0 && <Badge tone="danger">{intruders} intruder{intruders > 1 ? 's' : ''}</Badge>}
        </div>

        <div className="masthead-controls">
          <label className="check">
            <input type="checkbox" checked={autoRefresh} onChange={(e) => setAutoRefresh(e.target.checked)} />
            Auto refresh
          </label>
          <Button variant="quiet" onClick={manualRefresh}>Refresh now</Button>
          <span className="hint">{lastRefresh ? `Updated ${formatTime(lastRefresh.toISOString())}` : 'Not updated yet'}</span>
        </div>
      </header>

      <nav className="tabs" aria-label="Sections">
        {TABS.map((t) => (
          <button
            key={t.id}
            className={`tab ${tab === t.id ? 'is-active' : ''}`}
            aria-current={tab === t.id ? 'page' : undefined}
            onClick={() => setTab(t.id)}
          >
            {t.label}
          </button>
        ))}
      </nav>

      <main>
        {online === false && (
          <ErrorBanner
            error={error || 'The backend is not answering.'}
            onRetry={refresh}
          />
        )}

        {tab === 'overview' && (
          <div className="two-col">
            <SimulationPanel status={status} onChanged={manualRefresh} />
            <DevicePanel cityMap={cityMap} onChanged={manualRefresh} />
          </div>
        )}

        {tab === 'vehicles' && (
          <VehiclesPanel vehicles={vehicles} loading={loading} onChanged={manualRefresh} />
        )}

        {tab === 'flowers' && <FlowersPanel cityMap={cityMap} refreshKey={refreshKey} />}

        {tab === 'stems' && <StemsPanel cityMap={cityMap} />}
      </main>

      <footer className="footer">
        <span>Backend: <code>http://localhost:8080</code></span>
        <span>Vehicle actors are created on first sighting and only moved afterwards.</span>
      </footer>
    </div>
  );
}
