import { useState } from 'react';
import { api } from '../api.js';
import { Empty, ErrorMsg, Field, Loading, Modal, PageHeader } from '../components/ui.jsx';
import { useLoad } from '../lib.js';

function VaccineForm({ initial, onDone, onCancel }) {
  const [f, setF] = useState({
    name: initial?.name || '',
    description: initial?.description || '',
    totalDoses: initial?.totalDoses ?? 1,
    intervalDays: initial?.intervalDays ?? 0,
  });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setBusy(true);
    setError('');
    const body = { ...f, totalDoses: Number(f.totalDoses), intervalDays: Number(f.intervalDays) };
    try {
      if (initial) await api.put(`/vaccines/${initial.id}`, body);
      else await api.post('/vaccines', body);
      onDone();
    } catch (err) {
      setError(err.message);
      setBusy(false);
    }
  };

  return (
    <form onSubmit={submit} className="space-y-4">
      <ErrorMsg>{error}</ErrorMsg>
      <Field label="Name"><input className="input" required maxLength={100} value={f.name} onChange={set('name')} /></Field>
      <Field label="Description (optional)"><textarea className="input" rows={2} maxLength={500} value={f.description} onChange={set('description')} /></Field>
      <div className="grid grid-cols-2 gap-3">
        <Field label="Doses in the series"><input className="input" type="number" required min={1} max={20} value={f.totalDoses} onChange={set('totalDoses')} /></Field>
        <Field label="Days between doses"><input className="input" type="number" required min={0} max={3650} value={f.intervalDays} onChange={set('intervalDays')} /></Field>
      </div>
      <p className="text-xs text-ink-soft">Use 0 days if no follow-up dose should be scheduled automatically. Changing these numbers recalculates due dates for patients who already have doses.</p>
      <div className="flex justify-end gap-2">
        <button type="button" className="btn-ghost" onClick={onCancel}>Cancel</button>
        <button className="btn-primary" disabled={busy}>{busy ? 'Saving...' : initial ? 'Save changes' : 'Add vaccine'}</button>
      </div>
    </form>
  );
}

export default function AdminVaccines() {
  const [modal, setModal] = useState(null); // null | { initial? }
  const [actionError, setActionError] = useState('');
  const { data, error, loading, reload } = useLoad(() => api.get('/vaccines'));

  const remove = async (v) => {
    if (!window.confirm(`Delete ${v.name}?`)) return;
    try {
      await api.del(`/vaccines/${v.id}`);
      setActionError('');
      reload();
    } catch (e) {
      setActionError(e.message);
    }
  };

  return (
    <>
      <PageHeader title="Vaccines" subtitle="The catalogue doctors choose from when recording a dose.">
        <button className="btn-primary" onClick={() => setModal({})}>Add vaccine</button>
      </PageHeader>
      <div className="mb-3 space-y-2"><ErrorMsg>{error}</ErrorMsg><ErrorMsg>{actionError}</ErrorMsg></div>
      <div className="panel overflow-x-auto">
        {loading && !data ? <Loading /> : !data || data.length === 0 ? <Empty>No vaccines yet. Add the first one.</Empty> : (
          <table className="w-full">
            <thead><tr><th className="th">Name</th><th className="th">Doses</th><th className="th">Days between doses</th><th className="th">Description</th><th className="th"></th></tr></thead>
            <tbody>
              {data.map((v) => (
                <tr key={v.id}>
                  <td className="td font-medium">{v.name}</td>
                  <td className="td">{v.totalDoses}</td>
                  <td className="td">{v.intervalDays || '-'}</td>
                  <td className="td max-w-xs">{v.description || '-'}</td>
                  <td className="td whitespace-nowrap text-right">
                    <button className="btn-ghost mr-2" onClick={() => setModal({ initial: v })}>Edit</button>
                    <button className="btn-danger" onClick={() => remove(v)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
      {modal && (
        <Modal title={modal.initial ? 'Edit vaccine' : 'Add vaccine'} onClose={() => setModal(null)}>
          <VaccineForm initial={modal.initial} onCancel={() => setModal(null)} onDone={() => { setModal(null); reload(); }} />
        </Modal>
      )}
    </>
  );
}
