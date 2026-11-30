import { useState } from 'react';
import { api } from '../api.js';
import { useAuth } from '../AuthContext.jsx';
import { Badge, Empty, ErrorMsg, Field, Loading, Modal, PageHeader } from '../components/ui.jsx';
import { fmtDate, useLoad } from '../lib.js';

const ROLE_TONE = { ADMIN: 'brand', DOCTOR: 'good', PATIENT: 'neutral' };

function CreateUserForm({ onDone, onCancel }) {
  const [f, setF] = useState({ name: '', email: '', password: '', phone: '', role: 'DOCTOR' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setBusy(true);
    setError('');
    try {
      await api.post('/admin/users', { ...f, phone: f.phone || null });
      onDone();
    } catch (err) {
      setError(err.message);
      setBusy(false);
    }
  };

  return (
    <form onSubmit={submit} className="space-y-4">
      <ErrorMsg>{error}</ErrorMsg>
      <Field label="Role">
        <select className="input" value={f.role} onChange={set('role')}>
          <option value="DOCTOR">Doctor</option>
          <option value="ADMIN">Administrator</option>
          <option value="PATIENT">Patient</option>
        </select>
      </Field>
      <Field label="Full name"><input className="input" required maxLength={100} value={f.name} onChange={set('name')} /></Field>
      <Field label="Email"><input className="input" type="email" required value={f.email} onChange={set('email')} /></Field>
      <Field label="Temporary password (at least 8 characters)">
        <input className="input" type="text" required minLength={8} maxLength={72} autoComplete="off" value={f.password} onChange={set('password')} />
      </Field>
      <Field label="Phone (optional)"><input className="input" maxLength={20} value={f.phone} onChange={set('phone')} /></Field>
      <div className="flex justify-end gap-2">
        <button type="button" className="btn-ghost" onClick={onCancel}>Cancel</button>
        <button className="btn-primary" disabled={busy}>{busy ? 'Creating...' : 'Create user'}</button>
      </div>
    </form>
  );
}

export default function AdminUsers() {
  const { user: me } = useAuth();
  const [role, setRole] = useState('');
  const [creating, setCreating] = useState(false);
  const [actionError, setActionError] = useState('');
  const { data, error, loading, reload } = useLoad(() => api.get(`/admin/users${role ? `?role=${role}` : ''}`), [role]);

  const toggle = async (u) => {
    try {
      await api.patch(`/admin/users/${u.id}/enabled`, { enabled: !u.enabled });
      setActionError('');
      reload();
    } catch (e) {
      setActionError(e.message);
    }
  };

  return (
    <>
      <PageHeader title="Users" subtitle="Add doctors and administrators, or disable an account.">
        <select className="input" aria-label="Filter by role" value={role} onChange={(e) => setRole(e.target.value)}>
          <option value="">All roles</option>
          <option value="PATIENT">Patients</option>
          <option value="DOCTOR">Doctors</option>
          <option value="ADMIN">Administrators</option>
        </select>
        <button className="btn-primary" onClick={() => setCreating(true)}>Add user</button>
      </PageHeader>
      <div className="mb-3 space-y-2"><ErrorMsg>{error}</ErrorMsg><ErrorMsg>{actionError}</ErrorMsg></div>
      <div className="panel overflow-x-auto">
        {loading && !data ? <Loading /> : !data || data.length === 0 ? <Empty>No users found.</Empty> : (
          <table className="w-full">
            <thead><tr><th className="th">Name</th><th className="th">Email</th><th className="th">Role</th><th className="th">Joined</th><th className="th">Status</th><th className="th"></th></tr></thead>
            <tbody>
              {data.map((u) => (
                <tr key={u.id}>
                  <td className="td font-medium">{u.name}</td>
                  <td className="td">{u.email}</td>
                  <td className="td"><Badge tone={ROLE_TONE[u.role]}>{u.role.toLowerCase()}</Badge></td>
                  <td className="td">{fmtDate(u.createdAt?.slice(0, 10))}</td>
                  <td className="td">{u.enabled ? <Badge tone="good">Active</Badge> : <Badge tone="danger">Disabled</Badge>}</td>
                  <td className="td text-right">
                    <button className={u.enabled ? 'btn-danger' : 'btn-ghost'} disabled={u.id === me.id} onClick={() => toggle(u)}>
                      {u.enabled ? 'Disable' : 'Enable'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
      {creating && (
        <Modal title="Add user" onClose={() => setCreating(false)}>
          <CreateUserForm onCancel={() => setCreating(false)} onDone={() => { setCreating(false); reload(); }} />
        </Modal>
      )}
    </>
  );
}
