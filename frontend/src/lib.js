import { useEffect, useState } from 'react';

export function todayStr() {
  return new Date().toLocaleDateString('en-CA'); // YYYY-MM-DD in the user's local timezone
}

export function fmtDate(s) {
  if (!s) return '-';
  return new Date(`${s}T00:00:00`).toLocaleDateString(undefined, { day: 'numeric', month: 'short', year: 'numeric' });
}

export function daysUntil(s) {
  const a = new Date(`${s}T00:00:00`);
  const b = new Date(`${todayStr()}T00:00:00`);
  return Math.round((a - b) / 86400000);
}

/** Returns { text, tone } describing how close a due date is. */
export function dueInfo(s) {
  const d = daysUntil(s);
  if (d < 0) return { text: `Overdue by ${-d} day${d === -1 ? '' : 's'}`, tone: 'danger' };
  if (d === 0) return { text: 'Due today', tone: 'warn' };
  if (d <= 7) return { text: `Due in ${d} day${d === 1 ? '' : 's'}`, tone: 'warn' };
  return { text: `Due in ${d} days`, tone: 'neutral' };
}

/** Loads data on mount / when deps change. */
export function useLoad(fn, deps = []) {
  const [state, setState] = useState({ data: null, error: '', loading: true });
  const [tick, setTick] = useState(0);
  useEffect(() => {
    let alive = true;
    setState((s) => ({ ...s, loading: true, error: '' }));
    fn()
      .then((data) => alive && setState({ data, error: '', loading: false }))
      .catch((e) => alive && setState({ data: null, error: e.message, loading: false }));
    return () => { alive = false; };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [tick, ...deps]);
  return { ...state, reload: () => setTick((t) => t + 1) };
}
