import { createContext, useContext, useEffect, useState, useCallback } from 'react';
import { api, getToken, setToken, setUnauthorizedHandler } from './api.js';

const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(!!getToken());

  const logout = useCallback(() => {
    setToken(null);
    setUser(null);
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(logout);
    if (!getToken()) return;
    api.get('/auth/me')
      .then(setUser)
      .catch(() => setToken(null))
      .finally(() => setLoading(false));
  }, [logout]);

  const authenticate = async (path, payload) => {
    const res = await api.post(path, payload);
    setToken(res.token);
    setUser(res.user);
    return res.user;
  };

  const value = {
    user,
    loading,
    logout,
    login: (email, password) => authenticate('/auth/login', { email, password }),
    register: (payload) => authenticate('/auth/register', payload),
  };
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const homePath = (role) =>
  role === 'ADMIN' ? '/admin' : role === 'DOCTOR' ? '/doctor/patients' : '/dashboard';
