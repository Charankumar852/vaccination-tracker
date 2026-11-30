import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import { Badge, Empty, ErrorMsg, Loading, PageHeader } from '../components/ui.jsx';
import { fmtDate, useLoad } from '../lib.js';

export default function Patients() {
  const [q, setQ] = useState('');
  const [debounced, setDebounced] = useState('');
  useEffect(() => {
    const t = setTimeout(() => setDebounced(q.trim()), 250);
    return () => clearTimeout(t);
  }, [q]);

  const { data, error, loading } = useLoad(() => api.get(`/patients?q=${encodeURIComponent(debounced)}`), [debounced]);

  return (
    <>
      <PageHeader title="Patients" subtitle="Open a patient to view or record their vaccinations." />
      <input className="input mb-4 max-w-sm" type="search" placeholder="Search by name or email" aria-label="Search patients"
             value={q} onChange={(e) => setQ(e.target.value)} />
      <ErrorMsg>{error}</ErrorMsg>
      <div className="panel overflow-x-auto">
        {loading && !data ? <Loading /> : !data || data.length === 0 ? (
          <Empty>{debounced ? 'No patients match your search.' : 'No patients have registered yet.'}</Empty>
        ) : (
          <table className="w-full">
            <thead><tr><th className="th">Name</th><th className="th">Email</th><th className="th">Phone</th><th className="th">Date of birth</th><th className="th"></th></tr></thead>
            <tbody>
              {data.map((p) => (
                <tr key={p.id}>
                  <td className="td font-medium">{p.name} {!p.enabled && <Badge tone="neutral">Disabled</Badge>}</td>
                  <td className="td">{p.email}</td>
                  <td className="td">{p.phone || '-'}</td>
                  <td className="td">{fmtDate(p.dateOfBirth)}</td>
                  <td className="td text-right"><Link className="btn-ghost" to={`/doctor/patients/${p.id}`}>Open</Link></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  );
}
