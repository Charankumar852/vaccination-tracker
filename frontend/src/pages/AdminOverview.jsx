import { useState } from 'react';
import { api } from '../api.js';
import { ErrorMsg, Loading, PageHeader, Stat } from '../components/ui.jsx';
import { useLoad } from '../lib.js';

export default function AdminOverview() {
  const { data, error, loading, reload } = useLoad(() => api.get('/admin/stats'));
  const [busy, setBusy] = useState(false);
  const [msg, setMsg] = useState('');
  const [runError, setRunError] = useState('');

  const run = async () => {
    setBusy(true);
    setMsg('');
    setRunError('');
    try {
      const r = await api.post('/admin/reminders/run');
      setMsg(r.created === 0 ? 'No new reminders were needed.' : `${r.created} new reminder${r.created === 1 ? '' : 's'} created.`);
      reload();
    } catch (e) {
      setRunError(e.message);
    } finally {
      setBusy(false);
    }
  };

  if (loading && !data) return <Loading />;
  if (error) return <ErrorMsg>{error}</ErrorMsg>;

  return (
    <>
      <PageHeader title="Overview" subtitle="System-wide numbers." />
      <div className="mb-8 grid grid-cols-2 gap-3 md:grid-cols-4">
        <Stat label="Patients" value={data.patients} />
        <Stat label="Doctors" value={data.doctors} />
        <Stat label="Vaccines in catalogue" value={data.vaccines} />
        <Stat label="Doses recorded" value={data.dosesRecorded} />
        <Stat label="Overdue doses" value={data.overdue} tone={data.overdue ? 'danger' : undefined} />
        <Stat label="Due within reminder window" value={data.dueSoon} tone={data.dueSoon ? 'warn' : undefined} />
        <Stat label="Reminders created" value={data.remindersSent} />
        <Stat label="Administrators" value={data.admins} />
      </div>

      <section className="panel max-w-xl p-5">
        <h2 className="mb-1">Reminder job</h2>
        <p className="mb-4 text-sm text-ink-soft">
          Reminders are created automatically every day and when the server starts. Run the job now to create any that are missing.
          A dose is never reminded twice.
        </p>
        <div className="mb-3 space-y-2">
          <ErrorMsg>{runError}</ErrorMsg>
          {msg && <p role="status" className="text-sm text-good-700">{msg}</p>}
        </div>
        <button className="btn-primary" onClick={run} disabled={busy}>{busy ? 'Running...' : 'Run reminder job now'}</button>
      </section>
    </>
  );
}
