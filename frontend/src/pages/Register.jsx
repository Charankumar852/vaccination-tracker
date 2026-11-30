import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { homePath, useAuth } from '../AuthContext.jsx';
import { ErrorMsg, Field } from '../components/ui.jsx';
import { todayStr } from '../lib.js';

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [f, setF] = useState({ name: '', email: '', password: '', phone: '', dateOfBirth: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setBusy(true);
    setError('');
    try {
      const u = await register({ ...f, phone: f.phone || null, dateOfBirth: f.dateOfBirth || null });
      navigate(homePath(u.role), { replace: true });
    } catch (err) {
      setError(err.message);
      setBusy(false);
    }
  };

  return (
    <div className="mx-auto flex min-h-screen max-w-sm flex-col justify-center px-4 py-8">
      <h1 className="mb-1">Create your account</h1>
      <p className="mb-6 text-sm text-ink-soft">For patients. Doctors are added by an administrator.</p>
      <form onSubmit={submit} className="panel space-y-4 p-5">
        <ErrorMsg>{error}</ErrorMsg>
        <Field label="Full name"><input className="input" required maxLength={100} value={f.name} onChange={set('name')} /></Field>
        <Field label="Email"><input className="input" type="email" required autoComplete="email" value={f.email} onChange={set('email')} /></Field>
        <Field label="Password (at least 8 characters)">
          <input className="input" type="password" required minLength={8} maxLength={72} autoComplete="new-password" value={f.password} onChange={set('password')} />
        </Field>
        <Field label="Phone (optional)"><input className="input" maxLength={20} value={f.phone} onChange={set('phone')} /></Field>
        <Field label="Date of birth (optional)"><input className="input" type="date" max={todayStr()} value={f.dateOfBirth} onChange={set('dateOfBirth')} /></Field>
        <button className="btn-primary w-full" disabled={busy}>{busy ? 'Creating...' : 'Create account'}</button>
      </form>
      <p className="mt-4 text-center text-sm text-ink-soft">
        Already registered? <Link className="font-medium text-brand-700 underline" to="/login">Sign in</Link>
      </p>
    </div>
  );
}
