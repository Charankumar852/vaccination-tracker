import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api.js';
import { Badge, Empty, ErrorMsg, Field, Loading, Modal, PageHeader } from '../components/ui.jsx';
import { dueInfo, fmtDate, todayStr, useLoad } from '../lib.js';

function DoseForm({ vaccines, doses, initial, onSave, onCancel }) {
  const editing = !!initial;
  const nextDoseFor = (vaccineId) => {
    const v = vaccines.find((x) => String(x.id) === String(vaccineId));
    const given = doses.filter((d) => String(d.vaccineId) === String(vaccineId)).map((d) => d.doseNumber);
    const next = given.length ? Math.max(...given) + 1 : 1;
    return v ? Math.min(next, v.totalDoses) : 1;
  };

  const firstVaccine = vaccines[0]?.id ?? '';
  const [f, setF] = useState(
    editing
      ? { vaccineId: initial.vaccineId, doseNumber: initial.doseNumber, date: initial.dateAdministered, batch: initial.batchNumber || '', notes: initial.notes || '' }
      : { vaccineId: firstVaccine, doseNumber: nextDoseFor(firstVaccine), date: todayStr(), batch: '', notes: '' }
  );
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const vaccine = vaccines.find((v) => String(v.id) === String(f.vaccineId));

  const submit = async (e) => {
    e.preventDefault();
    setBusy(true);
    setError('');
    try {
      await onSave({
        vaccineId: Number(f.vaccineId),
        doseNumber: Number(f.doseNumber),
        dateAdministered: f.date,
        batchNumber: f.batch || null,
        notes: f.notes || null,
      });
    } catch (err) {
      setError(err.message);
      setBusy(false);
    }
  };

  return (
    <form onSubmit={submit} className="space-y-4">
      <ErrorMsg>{error}</ErrorMsg>
      <Field label="Vaccine">
        <select className="input" required disabled={editing} value={f.vaccineId}
                onChange={(e) => setF({ ...f, vaccineId: e.target.value, doseNumber: nextDoseFor(e.target.value) })}>
          {vaccines.map((v) => <option key={v.id} value={v.id}>{v.name}</option>)}
        </select>
      </Field>
      <div className="grid grid-cols-2 gap-3">
        <Field label={`Dose number${vaccine ? ` (1 to ${vaccine.totalDoses})` : ''}`}>
          <input className="input" type="number" required min={1} max={vaccine?.totalDoses || 20} value={f.doseNumber}
                 onChange={(e) => setF({ ...f, doseNumber: e.target.value })} />
        </Field>
        <Field label="Date given">
          <input className="input" type="date" required max={todayStr()} value={f.date} onChange={(e) => setF({ ...f, date: e.target.value })} />
        </Field>
      </div>
      <Field label="Batch number (optional)">
        <input className="input" maxLength={50} value={f.batch} onChange={(e) => setF({ ...f, batch: e.target.value })} />
      </Field>
      <Field label="Notes (optional)">
        <textarea className="input" rows={2} maxLength={500} value={f.notes} onChange={(e) => setF({ ...f, notes: e.target.value })} />
      </Field>
      <div className="flex justify-end gap-2">
        <button type="button" className="btn-ghost" onClick={onCancel}>Cancel</button>
        <button className="btn-primary" disabled={busy || !vaccines.length}>{busy ? 'Saving...' : editing ? 'Save changes' : 'Record dose'}</button>
      </div>
    </form>
  );
}

export default function PatientDetail() {
  const { id } = useParams();
  const [modal, setModal] = useState(null); // null | { initial?: dose }
  const [actionError, setActionError] = useState('');

  const { data, error, loading, reload } = useLoad(async () => {
    const [patient, vaccines, doses] = await Promise.all([
      api.get(`/patients/${id}`), api.get('/vaccines'), api.get(`/vaccinations/patient/${id}`),
    ]);
    return { patient, vaccines, doses };
  }, [id]);

  if (loading && !data) return <Loading />;
  if (error) return <ErrorMsg>{error}</ErrorMsg>;
  const { patient, vaccines, doses } = data;

  const save = async (payload) => {
    if (modal.initial) await api.put(`/vaccinations/${modal.initial.id}`, payload);
    else await api.post('/vaccinations', { ...payload, patientId: patient.id });
    setModal(null);
    setActionError('');
    reload();
  };

  const remove = async (d) => {
    if (!window.confirm(`Delete dose ${d.doseNumber} of ${d.vaccineName}? This cannot be undone.`)) return;
    try {
      await api.del(`/vaccinations/${d.id}`);
      setActionError('');
      reload();
    } catch (e) {
      setActionError(e.message);
    }
  };

  return (
    <>
      <Link to="/doctor/patients" className="mb-3 inline-block text-sm text-brand-700 underline">Back to patients</Link>
      <PageHeader title={patient.name} subtitle={`${patient.email}${patient.phone ? ` | ${patient.phone}` : ''}${patient.dateOfBirth ? ` | Born ${fmtDate(patient.dateOfBirth)}` : ''}`}>
        <button className="btn-primary" onClick={() => setModal({})} disabled={!patient.enabled}>Record a dose</button>
      </PageHeader>
      {!patient.enabled && <div className="mb-4"><Badge tone="neutral">This account is disabled</Badge></div>}
      <div className="mb-3"><ErrorMsg>{actionError}</ErrorMsg></div>

      <div className="panel overflow-x-auto">
        {doses.length === 0 ? (
          <Empty>No doses recorded for this patient yet.</Empty>
        ) : (
          <table className="w-full">
            <thead>
              <tr><th className="th">Vaccine</th><th className="th">Dose</th><th className="th">Date given</th><th className="th">Next dose</th><th className="th">Given by</th><th className="th">Batch / notes</th><th className="th"></th></tr>
            </thead>
            <tbody>
              {doses.map((d) => {
                const info = d.nextDueDate ? dueInfo(d.nextDueDate) : null;
                return (
                  <tr key={d.id}>
                    <td className="td font-medium">{d.vaccineName}</td>
                    <td className="td">{d.doseNumber} of {d.totalDoses}</td>
                    <td className="td">{fmtDate(d.dateAdministered)}</td>
                    <td className="td">
                      {info ? (<><div>{fmtDate(d.nextDueDate)}</div><Badge tone={info.tone}>{info.text}</Badge></>)
                        : d.doseNumber >= d.totalDoses ? <Badge tone="good">Series complete</Badge> : '-'}
                    </td>
                    <td className="td">{d.administeredBy || '-'}</td>
                    <td className="td max-w-[14rem]">{d.batchNumber || '-'}{d.notes && <div className="text-xs text-ink-soft">{d.notes}</div>}</td>
                    <td className="td whitespace-nowrap text-right">
                      <button className="btn-ghost mr-2" onClick={() => setModal({ initial: d })}>Edit</button>
                      <button className="btn-danger" onClick={() => remove(d)}>Delete</button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}
      </div>

      {modal && (
        <Modal title={modal.initial ? 'Edit dose' : 'Record a dose'} onClose={() => setModal(null)}>
          <DoseForm vaccines={vaccines} doses={doses} initial={modal.initial} onSave={save} onCancel={() => setModal(null)} />
        </Modal>
      )}
    </>
  );
}
