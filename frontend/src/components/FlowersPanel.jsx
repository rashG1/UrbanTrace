import { useEffect, useState } from 'react';
import { api } from '../api';
import { Badge, Button, Empty, ErrorBanner, Panel } from './ui';

/** One card per flower on the map, showing what its node device has detected. */
export default function FlowersPanel({ cityMap, refreshKey }) {
  const flowers = cityMap?.flowers ?? [];
  const [detections, setDetections] = useState({});
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  async function load() {
    if (flowers.length === 0) return;
    setLoading(true);
    setError(null);
    try {
      const entries = await Promise.all(
        flowers.map(async (f) => [f.id, await api.flowerDetections(f.id)]),
      );
      setDetections(Object.fromEntries(entries));
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); /* eslint-disable-next-line */ }, [cityMap, refreshKey]);

  return (
    <Panel
      title="Flower nodes"
      hint="Each flower has four petals and a device that logs the vehicles it sees."
      actions={<Button variant="quiet" onClick={load} disabled={loading}>{loading ? 'Refreshing…' : 'Refresh'}</Button>}
    >
      <ErrorBanner error={error} onRetry={load} onDismiss={() => setError(null)} />

      {flowers.length === 0 ? (
        <Empty>No city map loaded. Check that the backend is running.</Empty>
      ) : (
        <div className="card-grid">
          {flowers.map((f) => {
            const d = detections[f.id];
            const seen = d?.vehicleIds ?? [];
            return (
              <article key={f.id} className="card">
                <header>
                  <h3>{f.id}</h3>
                  <span className="card-sub">{f.name}</span>
                </header>
                <div className="petals" aria-label={`Petals of ${f.id}`}>
                  {f.petalIds.map((p) => <span key={p} className="petal">{p}</span>)}
                </div>
                <dl className="deflist compact">
                  <div>
                    <dt>Total detections</dt>
                    <dd>{d?.totalDetections ?? 0}</dd>
                  </div>
                  <div>
                    <dt>Distinct vehicles</dt>
                    <dd>{seen.length}</dd>
                  </div>
                </dl>
                {seen.length > 0 ? (
                  <div className="chiplist">
                    {seen.slice(0, 12).map((v) => <Badge key={v}>{v}</Badge>)}
                    {seen.length > 12 && <span className="hint">+{seen.length - 12} more</span>}
                  </div>
                ) : (
                  <p className="hint">Nothing detected yet.</p>
                )}
              </article>
            );
          })}
        </div>
      )}
    </Panel>
  );
}
