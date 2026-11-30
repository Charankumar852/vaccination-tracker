import { useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import { Badge, Empty, ErrorMsg, Loading, PageHeader } from '../components/ui.jsx';
import { dueInfo, fmtDate, useLoad } from '../lib.js';

export default function Upcoming() {
  const [days, setDays] = useState(30);
  const { data, error, loading } = useLoad(() => api.get(`/vaccinations/upcoming?days=${days}`), [days]);

  return (
    <>
      <PageHeader title="Upcoming doses" subtitle="Doses that are due soon or already overdue, across all patients.">
        <select className="input" aria-label="Time window" value={days} onChange={(e) => setDays(Number(e.target.value))}>
          <option value={7}>Next 7 days</option>
          <option value={30}>Next 30 days</option>
          <option value={90}>Next 90 days</option>
        </select>
      </PageHeader>
      <ErrorMsg>{error}</ErrorMsg>
      <div className="panel overflow-x-auto">
        {loading && !data ? <Loading /> : !data || data.length === 0 ? (
          <Empty>No doses are due in this period.</Empty>
        ) : (
          <table className="w-full">
            <thead><tr><th className="th">Patient</th><th className="th">Vaccine</th><th className="th">Dose due</th><th className="th">Due date</th><th className="th">Status</th><th className="th"></th></tr></thead>
            <tbody>
              {data.map((d) => {
                const info = dueInfo(d.nextDueDate);
                return (
                  <tr key={d.id}>
                    <td className="td font-medium">{d.patientName}</td>
                    <td className="td">{d.vaccineName}</td>
                    <td className="td">{d.doseNumber + 1} of {d.totalDoses}</td>
                    <td className="td">{fmtDate(d.nextDueDate)}</td>
                    <td className="td"><Badge tone={info.tone}>{info.text}</Badge></td>
                    <td className="td text-right"><Link className="btn-ghost" to={`/doctor/patients/${d.patientId}`}>Open patient</Link></td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}
      </div>
    </>
  );
}
