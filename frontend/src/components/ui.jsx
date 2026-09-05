import { useId } from 'react';

/** A bordered section with a title and an optional one-line explanation. */
export function Panel({ title, hint, actions, children }) {
  return (
    <section className="panel">
      <header className="panel-head">
        <div>
          <h2>{title}</h2>
          {hint && <p className="hint">{hint}</p>}
        </div>
        {actions && <div className="panel-actions">{actions}</div>}
      </header>
      <div className="panel-body">{children}</div>
    </section>
  );
}

export function Button({ variant = 'default', children, ...rest }) {
  return (
    <button type="button" className={`btn btn-${variant}`} {...rest}>
      {children}
    </button>
  );
}

/** Label and control are always tied together so clicking the label focuses the field. */
export function Field({ label, hint, children }) {
  const id = useId();
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      {typeof children === 'function' ? children(id) : children}
      {hint && <span className="field-hint">{hint}</span>}
    </div>
  );
}

export function Select({ value, onChange, options, id, ...rest }) {
  return (
    <select id={id} value={value} onChange={(e) => onChange(e.target.value)} {...rest}>
      {options.map((o) => (
        <option key={o} value={o}>{o}</option>
      ))}
    </select>
  );
}

/** Errors are announced, not just drawn, and always offer a way forward. */
export function ErrorBanner({ error, onRetry, onDismiss }) {
  if (!error) return null;
  return (
    <div className="banner banner-error" role="alert">
      <strong>Something went wrong.</strong>
      <span>{String(error)}</span>
      <span className="banner-actions">
        {onRetry && <Button variant="quiet" onClick={onRetry}>Try again</Button>}
        {onDismiss && <Button variant="quiet" onClick={onDismiss}>Dismiss</Button>}
      </span>
    </div>
  );
}

export function Notice({ children }) {
  if (!children) return null;
  return <div className="banner banner-ok" role="status">{children}</div>;
}

export function Badge({ tone = 'neutral', children }) {
  return <span className={`badge badge-${tone}`}>{children}</span>;
}

export function StatusDot({ on, labelOn, labelOff }) {
  return (
    <span className="status-dot-wrap">
      <span className={`status-dot ${on ? 'on' : 'off'}`} aria-hidden="true" />
      {on ? labelOn : labelOff}
    </span>
  );
}

/** Shown instead of an empty table, so a blank area never looks like a bug. */
export function Empty({ children }) {
  return <p className="empty">{children}</p>;
}

export function DefinitionList({ items }) {
  return (
    <dl className="deflist">
      {items.map(([term, value]) => (
        <div key={term}>
          <dt>{term}</dt>
          <dd>{value ?? '—'}</dd>
        </div>
      ))}
    </dl>
  );
}

export const toneForVehicle = (status) =>
  status === 'BLOCKED' ? 'danger' : status === 'WAITING' ? 'warn' : 'ok';

export const toneForType = (type) =>
  type === 'INTRUDER' ? 'danger' : type === 'EMERGENCY' ? 'warn' : 'neutral';

export function formatTime(iso) {
  if (!iso) return '—';
  const d = new Date(iso);
  return Number.isNaN(d.getTime()) ? iso : d.toLocaleTimeString();
}
