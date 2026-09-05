import { useEffect, useState } from 'react';
import { api, VEHICLE_TYPES } from '../api';
import { Button, ErrorBanner, Field, Notice, Panel, Select, DefinitionList } from './ui';

/**
 * Sends one device message by hand. Sending the same vehicle id twice at different
 * flowers is the quickest way to see the create-once-then-update rule at work.
 */
export default function DevicePanel({ cityMap, onChanged }) {
  const flowers = cityMap?.flowers ?? [];
  const [flowerId, setFlowerId] = useState('');
  const [petalId, setPetalId] = useState('');
  const [vehicleId, setVehicleId] = useState('V100');
  const [type, setType] = useState('CAR');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const [result, setResult] = useState(null);

  // Default to the first flower once the map arrives, so the form is never half empty.
  useEffect(() => {
    if (!flowerId && flowers.length > 0) setFlowerId(flowers[0].id);
  }, [flowers, flowerId]);

  const petals = flowers.find((f) => f.id === flowerId)?.petalIds ?? [];
  useEffect(() => {
    if (petals.length > 0 && !petals.includes(petalId)) setPetalId(petals[0]);
  }, [petals, petalId]);

  const canSend = Boolean(flowerId && petalId && vehicleId.trim());

  async function send() {
    setBusy(true);
    setError(null);
    setResult(null);
    try {
      const response = await api.sendDeviceMessage({
        flowerId,
        petalId,
        vehicleId: vehicleId.trim(),
        type,
      });
      setResult(response);
      onChanged();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <Panel
      title="Send a device message"
      hint="Acts exactly like a roadside reader on a flower node spotting a vehicle."
    >
      <ErrorBanner error={error} onDismiss={() => setError(null)} />

      <div className="form-grid">
        <Field label="Flower node">
          {(id) => (
            <Select
              id={id}
              value={flowerId}
              onChange={setFlowerId}
              options={flowers.map((f) => f.id)}
            />
          )}
        </Field>
        <Field label="Petal" hint="Only petals that exist on this flower.">
          {(id) => <Select id={id} value={petalId} onChange={setPetalId} options={petals} />}
        </Field>
        <Field label="Vehicle id" hint="Reuse an id to move that vehicle instead of creating one.">
          {(id) => (
            <input
              id={id}
              value={vehicleId}
              onChange={(e) => setVehicleId(e.target.value)}
              onKeyDown={(e) => { if (e.key === 'Enter' && canSend && !busy) send(); }}
            />
          )}
        </Field>
        <Field label="Vehicle type">
          {(id) => <Select id={id} value={type} onChange={setType} options={VEHICLE_TYPES} />}
        </Field>
      </div>

      <div className="row">
        <Button variant="primary" disabled={busy || !canSend} onClick={send}>
          {busy ? 'Sending…' : 'Send message'}
        </Button>
      </div>

      {result && (
        <>
          <Notice>Reported {result.vehicleId} at {result.currentFlowerId}, petal {result.currentPetalId ?? '—'}.</Notice>
          <DefinitionList
            items={[
              ['Type', result.type],
              ['State', result.status],
              ['Entered the city at', result.entryFlowerId],
              ['Nodes passed', result.visitedFlowerIds?.join(' → ')],
            ]}
          />
        </>
      )}
    </Panel>
  );
}
