import { useMemo, useState } from 'react';
import { api, VEHICLE_TYPES } from '../api';
import {
  Badge, Button, DefinitionList, Empty, ErrorBanner, Field, Notice, Panel, Select,
  formatTime, toneForType, toneForVehicle,
} from './ui';

export default function VehiclesPanel({ vehicles, loading, onChanged }) {
  const [typeFilter, setTypeFilter] = useState('ALL');
  const [selected, setSelected] = useState(null);
  const [error, setError] = useState(null);
  const [notice, setNotice] = useState('');
  const [busyId, setBusyId] = useState(null);

  const shown = useMemo(
    () => (typeFilter === 'ALL' ? vehicles : vehicles.filter((v) => v.type === typeFilter)),
    [vehicles, typeFilter],
  );

  const detail = selected ? vehicles.find((v) => v.vehicleId === selected) : null;

  async function act(vehicleId, action, message) {
    setBusyId(vehicleId);
    setError(null);
    setNotice('');
    try {
      await action();
      setNotice(message);
      onChanged();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusyId(null);
    }
  }

  function block(vehicleId) {
    // Asking for a reason doubles as a confirmation step for a disruptive action.
    const reason = window.prompt(`Why is ${vehicleId} being blocked?`, 'manual hold');
    if (reason === null) return;
    act(vehicleId, () => api.blockVehicle(vehicleId, reason || 'manual hold'), `${vehicleId} blocked.`);
  }

  return (
    <Panel
      title="Vehicles"
      hint="Every vehicle a node device has reported. One actor per vehicle, created on first sighting."
      actions={
        <Field label="Show type">
          {(id) => (
            <Select
              id={id}
              value={typeFilter}
              onChange={setTypeFilter}
              options={['ALL', ...VEHICLE_TYPES]}
            />
          )}
        </Field>
      }
    >
      <ErrorBanner error={error} onDismiss={() => setError(null)} />
      <Notice>{notice}</Notice>

      <p className="count" aria-live="polite">
        {loading && vehicles.length === 0
          ? 'Loading vehicles…'
          : `${shown.length} of ${vehicles.length} vehicle${vehicles.length === 1 ? '' : 's'} shown`}
      </p>

      {shown.length === 0 ? (
        <Empty>
          No vehicles yet. Start the simulation, or send a device message by hand, and they
          will appear here.
        </Empty>
      ) : (
        <div className="table-scroll">
          <table>
            <caption className="sr-only">Vehicles known to the city</caption>
            <thead>
              <tr>
                <th scope="col">Vehicle</th>
                <th scope="col">Type</th>
                <th scope="col">State</th>
                <th scope="col">At flower</th>
                <th scope="col">Petal</th>
                <th scope="col">Nodes passed</th>
                <th scope="col">Last seen</th>
                <th scope="col">Actions</th>
              </tr>
            </thead>
            <tbody>
              {shown.map((v) => (
                <tr key={v.vehicleId} className={selected === v.vehicleId ? 'is-selected' : undefined}>
                  <th scope="row">
                    <button className="linkish" onClick={() => setSelected(v.vehicleId)}>
                      {v.vehicleId}
                    </button>
                  </th>
                  <td><Badge tone={toneForType(v.type)}>{v.type}</Badge></td>
                  <td><Badge tone={toneForVehicle(v.status)}>{v.status}</Badge></td>
                  <td>{v.currentFlowerId}</td>
                  <td>{v.currentPetalId ?? '—'}</td>
                  <td>{v.visitedFlowerIds?.length ?? 0}</td>
                  <td>{formatTime(v.lastSeenAt)}</td>
                  <td className="actions-cell">
                    {v.status === 'BLOCKED' ? (
                      <Button
                        variant="quiet"
                        disabled={busyId === v.vehicleId}
                        onClick={() => act(v.vehicleId, () => api.unblockVehicle(v.vehicleId), `${v.vehicleId} released.`)}
                      >
                        Release
                      </Button>
                    ) : (
                      <Button
                        variant="quiet"
                        disabled={busyId === v.vehicleId}
                        onClick={() => block(v.vehicleId)}
                      >
                        Block
                      </Button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {detail && (
        <div className="subpanel">
          <header className="subpanel-head">
            <h3>{detail.vehicleId}</h3>
            <Button variant="quiet" onClick={() => setSelected(null)}>Close</Button>
          </header>
          <DefinitionList
            items={[
              ['Type', detail.type],
              ['State', detail.status],
              ['Entered at', detail.entryFlowerId],
              ['Currently at', `${detail.currentFlowerId} · petal ${detail.currentPetalId ?? '—'}`],
              ['Last seen', formatTime(detail.lastSeenAt)],
            ]}
          />
          <h4>Route so far</h4>
          <ol className="route">
            {detail.visitedFlowerIds?.map((f, i) => (
              <li key={`${f}-${i}`}>{f}</li>
            ))}
          </ol>
        </div>
      )}
    </Panel>
  );
}
