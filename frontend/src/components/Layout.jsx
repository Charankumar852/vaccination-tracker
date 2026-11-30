import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../AuthContext.jsx';

const NAV = {
  PATIENT: [{ to: '/dashboard', label: 'My vaccinations' }],
  DOCTOR: [
    { to: '/doctor/patients', label: 'Patients' },
    { to: '/doctor/upcoming', label: 'Upcoming doses' },
  ],
  ADMIN: [
    { to: '/admin', label: 'Overview', end: true },
    { to: '/doctor/patients', label: 'Patients' },
    { to: '/doctor/upcoming', label: 'Upcoming doses' },
    { to: '/admin/users', label: 'Users' },
    { to: '/admin/vaccines', label: 'Vaccines' },
  ],
};

export default function Layout() {
  const { user, logout } = useAuth();
  return (
    <div className="min-h-screen">
      <header className="border-b border-line bg-white">
        <div className="mx-auto flex max-w-6xl flex-wrap items-center gap-x-6 gap-y-2 px-4 py-3">
          <div className="flex items-center gap-2 font-semibold text-brand-700">
            <svg width="22" height="22" viewBox="0 0 32 32" aria-hidden="true">
              <rect width="32" height="32" rx="7" fill="#0b5d6b" />
              <path d="M16 8v16M8 16h16" stroke="white" strokeWidth="3.5" strokeLinecap="round" />
            </svg>
            Vaccination Tracker
          </div>
          <nav className="flex flex-1 flex-wrap gap-1" aria-label="Main">
            {NAV[user.role].map((n) => (
              <NavLink key={n.to} to={n.to} end={n.end}
                className={({ isActive }) =>
                  `rounded-md px-3 py-1.5 text-sm font-medium ${isActive ? 'bg-brand-50 text-brand-700' : 'text-ink-soft hover:bg-slate-100'}`}>
                {n.label}
              </NavLink>
            ))}
          </nav>
          <div className="flex items-center gap-3 text-sm">
            <span className="text-ink-soft">{user.name} <span className="text-xs">({user.role.toLowerCase()})</span></span>
            <button className="btn-ghost" onClick={logout}>Sign out</button>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-4 py-8">
        <Outlet />
      </main>
    </div>
  );
}
