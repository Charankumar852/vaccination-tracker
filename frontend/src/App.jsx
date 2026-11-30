import { Navigate, Route, Routes } from 'react-router-dom';
import { homePath, useAuth } from './AuthContext.jsx';
import Layout from './components/Layout.jsx';
import { Loading } from './components/ui.jsx';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import PatientDashboard from './pages/PatientDashboard.jsx';
import Patients from './pages/Patients.jsx';
import PatientDetail from './pages/PatientDetail.jsx';
import Upcoming from './pages/Upcoming.jsx';
import AdminOverview from './pages/AdminOverview.jsx';
import AdminUsers from './pages/AdminUsers.jsx';
import AdminVaccines from './pages/AdminVaccines.jsx';

function Protected({ roles, children }) {
  const { user, loading } = useAuth();
  if (loading) return <Loading />;
  if (!user) return <Navigate to="/login" replace />;
  if (roles && !roles.includes(user.role)) return <Navigate to={homePath(user.role)} replace />;
  return children;
}

function Guest({ children }) {
  const { user, loading } = useAuth();
  if (loading) return <Loading />;
  if (user) return <Navigate to={homePath(user.role)} replace />;
  return children;
}

export default function App() {
  const { user, loading } = useAuth();
  const staff = ['DOCTOR', 'ADMIN'];
  return (
    <Routes>
      <Route path="/login" element={<Guest><Login /></Guest>} />
      <Route path="/register" element={<Guest><Register /></Guest>} />

      <Route element={<Protected><Layout /></Protected>}>
        <Route path="/dashboard" element={<Protected roles={['PATIENT']}><PatientDashboard /></Protected>} />
        <Route path="/doctor/patients" element={<Protected roles={staff}><Patients /></Protected>} />
        <Route path="/doctor/patients/:id" element={<Protected roles={staff}><PatientDetail /></Protected>} />
        <Route path="/doctor/upcoming" element={<Protected roles={staff}><Upcoming /></Protected>} />
        <Route path="/admin" element={<Protected roles={['ADMIN']}><AdminOverview /></Protected>} />
        <Route path="/admin/users" element={<Protected roles={['ADMIN']}><AdminUsers /></Protected>} />
        <Route path="/admin/vaccines" element={<Protected roles={['ADMIN']}><AdminVaccines /></Protected>} />
      </Route>

      <Route path="*" element={loading ? <Loading /> : <Navigate to={user ? homePath(user.role) : '/login'} replace />} />
    </Routes>
  );
}
