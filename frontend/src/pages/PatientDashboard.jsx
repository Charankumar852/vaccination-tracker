import { api } from '../api.js';
import { useAuth } from '../AuthContext.jsx';
import { Badge, Empty, ErrorMsg, Loading, PageHeader, Stat } from '../components/ui.jsx';
import { dueInfo, fmtDate, useLoad } from '../lib.js';

export default function PatientDashboard() {
  const { user } = useAuth();
  const { data, error, loading } = useLoad(async () => {
    const [doses, reminders] = await Promise.all([api.get('/vaccinations/me'), api.get('/reminders/me')]);
    return { doses, reminders };
  });

  if (loading) return <Loading />;
  if (error) return <ErrorMsg>{error}</ErrorMsg>;

  const { doses, reminders } = data;
  const upcoming = doses.filter((d) => d.nextDueDate).sort((a, b) => a.nextDueDate.localeCompare(b.nextDueDate));
  const overdue = upcoming.filter((d) => d.overdue).length;

  return (
    <>
      <PageHeader title={`Hello, ${user.name.split(' ')[0]}`} subtitle="Your vaccination record and what is coming up." />

      <div className="mb-8 grid grid-cols-1 gap-3 sm:grid-cols-3">
        <Stat label="Doses received" value={doses.length} />
        <Stat label="Doses coming up" value={upcoming.length} tone={upcoming.length ? 'warn' : undefined} />
        <Stat label="Overdue" value={overdue} tone={overdue ? 'danger' : undefined} />
      </div>

      <section className="mb-8">
        <h2 className="mb-3">Next doses due</h2>
        <div className="panel overflow-x-auto">
          {upcoming.length === 0 ? (
            <Empty>No doses are due. Your doctor schedules the next dose when they record one.</Empty>
          ) : (
            <table className="w-full">
              <thead><tr><th className="th">Vaccine</th><th className="th">Dose</th><th className="th">Due date</th><th className="th">Status</th></tr></thead>
              <tbody>
                {upcoming.map((d) => {
                  const info = dueInfo(d.nextDueDate);
                  return (
                    <tr key={d.id}>
                      <td className="td font-medium">{d.vaccineName}</td>
                      <td className="td">{d.doseNumber + 1} of {d.totalDoses}</td>
                      <td className="td">{fmtDate(d.nextDueDate)}</td>
                      <td className="td"><Badge tone={info.tone}>{info.text}</Badge></td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          )}
        </div>
      </section>

      <section className="mb-8">
        <h2 className="mb-3">Reminders</h2>
        <div className="panel">
          {reminders.length === 0 ? (
            <Empty>No reminders yet. You will see one here when a dose is within the reminder window.</Empty>
          ) : (
            <ul className="divide-y divide-line">
              {reminders.map((r) => (
                <li key={r.id} className="flex flex-wrap items-center justify-between gap-2 px-4 py-3 text-sm">
                  <span>
                    <span className="font-medium">{r.vaccineName}</span>, dose {r.doseNumber} is due on {fmtDate(r.dueDate)}
                  </span>
                  <span className="flex gap-2">
                    {r.overdue && <Badge tone="danger">Overdue</Badge>}
                    {r.emailSent && <Badge tone="brand">Emailed</Badge>}
                  </span>
                </li>
              ))}
            </ul>
          )}
        </div>
      </section>

      <section>
        <h2 className="mb-3">Dose history</h2>
        <div className="panel overflow-x-auto">
          {doses.length === 0 ? (
            <Empty>No vaccinations recorded yet. Your doctor will add them after each visit.</Empty>
          ) : (
            <table className="w-full">
              <thead><tr><th className="th">Vaccine</th><th className="th">Dose</th><th className="th">Date given</th><th className="th">Given by</th><th className="th">Batch</th></tr></thead>
              <tbody>
                {doses.map((d) => (
                  <tr key={d.id}>
                    <td className="td font-medium">{d.vaccineName}</td>
                    <td className="td">{d.doseNumber} of {d.totalDoses}</td>
                    <td className="td">{fmtDate(d.dateAdministered)}</td>
                    <td className="td">{d.administeredBy || '-'}</td>
                    <td className="td">{d.batchNumber || '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </section>
    </>
  );
}
