import { useEffect, useState } from 'react';
import { api } from '../api';
import { Badge, Button, Empty, ErrorBanner, Field, Notice, Panel } from './ui';

/** Create a stem over a set of flowers, then ask it which of them answered. */
export default function StemsPanel({ cityMap }) {
  const flowers = cityMap?.flowers ?? [];
  const [stemId, setStemId] = useState('S01');
  const [chosen, setChosen] = useState([]);
  const [known, setKnown] = useState([]);
  const [presence, setPresence] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const [notice, setNotice] = useState('');

  // Preselect every flower on the map - the common case, and one less thing to recall.
  useEffect(() => {
    if (chosen.length === 0 && flowers.length > 0) setChosen(flowers.map((f) => f.id));
  }, [flowers, chosen.length]);

  const toggle = (id) =>
    setChosen((c) => (c.includes(id) ? c.filter((x) => x !== id) : [...c, id]));

  const canCreate = stemId.trim().length > 0 && chosen.length > 0 && !known.includes(stemId.trim());

  async function run(action, message, after) {
    setBusy(true);
    setError(null);
    setNotice('');
    try {
      const result = await action();
      setNotice(message);
      after?.(result);
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <Panel
      title="Stems"
      hint="A stem groups flowers and can ask all of them at once whether they are alive."
    >
      <ErrorBanner error={error} onDismiss={() => setError(null)} />
      <Notice>{notice}</Notice>

      <div className="form-grid">
        <Field label="Stem id" hint={known.includes(stemId.trim()) ? 'This stem already exists.' : 'Any short name.'}>
          {(id) => (
            <input
              id={id}
              value={stemId}
              onChange={(e) => setStemId(e.target.value)}
              aria-invalid={known.includes(stemId.trim()) || undefined}
            />
          )}
        </Field>
      </div>

      <fieldset className="fieldset">
        <legend>Flowers on this stem</legend>
        <div className="checkrow">
          {flowers.map((f) => (
            <label key={f.id} className="check">
              <input type="checkbox" checked={chosen.includes(f.id)} onChange={() => toggle(f.id)} />
              {f.id}
            </label>
          ))}
        </div>
        {chosen.length === 0 && <p className="field-hint">Pick at least one flower.</p>}
      </fieldset>

      <div className="row">
        <Button
          variant="primary"
          disabled={busy || !canCreate}
          onClick={() =>
            run(
              () => api.createStem(stemId.trim(), chosen),
              `Stem ${stemId.trim()} created with ${chosen.length} flower(s).`,
              () => setKnown((k) => [...new Set([...k, stemId.trim()])]),
            )
          }
        >
          Create stem
        </Button>
        <Button
          variant="default"
          disabled={busy || !known.includes(stemId.trim())}
          onClick={() =>
            run(() => api.stemPresence(stemId.trim()), 'Presence check finished.', setPresence)
          }
        >
          Check presence
        </Button>
      </div>

      {known.length === 0 ? (
        <Empty>No stem created in this session yet.</Empty>
      ) : (
        <p className="hint">Created here: {known.join(', ')}</p>
      )}

      {presence && (
        <div className="subpanel">
          <h3>Presence of {presence.stemId}</h3>
          <p>{presence.message}</p>
          <h4>Answered</h4>
          <div className="chiplist">
            {presence.presentFlowers?.length > 0
              ? presence.presentFlowers.map((f) => (
                  <Badge key={f.flowerId} tone="ok">
                    {f.flowerId} ({f.petalIds?.length ?? 0} petals)
                  </Badge>
                ))
              : <span className="hint">None</span>}
          </div>
          <h4>Did not answer</h4>
          <div className="chiplist">
            {presence.missingFlowerIds?.length > 0
              ? presence.missingFlowerIds.map((f) => <Badge key={f} tone="danger">{f}</Badge>)
              : <span className="hint">None — every flower replied.</span>}
          </div>
        </div>
      )}
    </Panel>
  );
}
