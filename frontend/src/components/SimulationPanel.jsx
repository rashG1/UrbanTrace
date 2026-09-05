import { useState } from 'react';
import { api } from '../api';
import { Button, DefinitionList, ErrorBanner, Field, Notice, Panel, StatusDot, formatTime } from './ui';

const PRESETS = [1, 5, 15, 60];

export default function SimulationPanel({ status, onChanged }) {
  const [minutes, setMinutes] = useState(1);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const [notice, setNotice] = useState('');

  const running = Boolean(status?.running);

  async function run(action, message) {
    setBusy(true);
    setError(null);
    setNotice('');
    try {
      await action();
      setNotice(message);
      onChanged();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <Panel
      title="Simulation"
      hint="Fake node devices report vehicles into the city, one message per second."
    >
      <ErrorBanner error={error} onDismiss={() => setError(null)} />
      <Notice>{notice}</Notice>

      <DefinitionList
        items={[
          ['State', <StatusDot key="s" on={running} labelOn="Running" labelOff="Stopped" />],
          ['Run length', status?.durationMinutes ? `${status.durationMinutes} min` : '—'],
          ['Started', formatTime(status?.startedAt)],
          ['Ends at', formatTime(status?.endsAt)],
          ['Messages sent', status?.messagesSent ?? 0],
          ['Vehicles on the road', status?.vehiclesOnRoad ?? 0],
        ]}
      />

      <div className="row row-end">
        <Field label="Run for (minutes)" hint="Between 1 and 180.">
          {(id) => (
            <input
              id={id}
              type="number"
              min="1"
              max="180"
              value={minutes}
              disabled={running}
              onChange={(e) => setMinutes(Number(e.target.value))}
            />
          )}
        </Field>

        <div className="presets" role="group" aria-label="Common run lengths">
          {PRESETS.map((m) => (
            <Button
              key={m}
              variant={minutes === m ? 'chosen' : 'quiet'}
              disabled={running}
              onClick={() => setMinutes(m)}
            >
              {m} min
            </Button>
          ))}
        </div>
      </div>

      <div className="row">
        {/* Start is disabled while running so a second run cannot be triggered by mistake. */}
        <Button
          variant="primary"
          disabled={busy || running || minutes < 1 || minutes > 180}
          onClick={() => run(() => api.startSimulation(minutes), `Simulation started for ${minutes} minute(s).`)}
        >
          {busy ? 'Working…' : 'Start simulation'}
        </Button>
        {/* Stop stays reachable at all times - the operator is never trapped in a run. */}
        <Button
          variant="danger"
          disabled={busy || !running}
          onClick={() => run(() => api.stopSimulation(), 'Simulation stopped.')}
        >
          Stop
        </Button>
      </div>

      {running && (
        <p className="hint">
          The run also stops on its own at {formatTime(status?.endsAt)}.
        </p>
      )}
    </Panel>
  );
}
