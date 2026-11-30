const tones = {
  neutral: 'bg-slate-100 text-ink-soft',
  danger: 'bg-alert-50 text-alert-600',
  warn: 'bg-caution-50 text-caution-700',
  good: 'bg-good-50 text-good-700',
  brand: 'bg-brand-50 text-brand-700',
};

export function Badge({ tone = 'neutral', children }) {
  return <span className={`badge ${tones[tone]}`}>{children}</span>;
}

export function ErrorMsg({ children }) {
  if (!children) return null;
  return (
    <div role="alert" className="rounded-md border border-alert-600/30 bg-alert-50 px-3 py-2 text-sm text-alert-600">
      {children}
    </div>
  );
}

export function Loading() {
  return <p className="py-10 text-center text-sm text-ink-soft">Loading...</p>;
}

export function Empty({ children }) {
  return <p className="px-4 py-10 text-center text-sm text-ink-soft">{children}</p>;
}

export function PageHeader({ title, subtitle, children }) {
  return (
    <div className="mb-6 flex flex-wrap items-end justify-between gap-3">
      <div>
        <h1>{title}</h1>
        {subtitle && <p className="mt-1 text-sm text-ink-soft">{subtitle}</p>}
      </div>
      <div className="flex gap-2">{children}</div>
    </div>
  );
}

export function Field({ label, children }) {
  return (
    <label className="block">
      <span className="label">{label}</span>
      {children}
    </label>
  );
}

export function Modal({ title, onClose, children }) {
  return (
    <div className="fixed inset-0 z-20 flex items-start justify-center overflow-y-auto bg-ink/40 p-4" onClick={onClose}>
      <div role="dialog" aria-modal="true" aria-label={title}
           className="panel mt-12 w-full max-w-lg p-5 shadow-xl" onClick={(e) => e.stopPropagation()}>
        <h2 className="mb-4">{title}</h2>
        {children}
      </div>
    </div>
  );
}

export function Stat({ label, value, tone }) {
  const color = tone === 'danger' ? 'text-alert-600' : tone === 'warn' ? 'text-caution-700' : 'text-ink';
  return (
    <div className="panel px-4 py-3">
      <div className={`text-2xl font-semibold ${color}`}>{value}</div>
      <div className="text-sm text-ink-soft">{label}</div>
    </div>
  );
}
