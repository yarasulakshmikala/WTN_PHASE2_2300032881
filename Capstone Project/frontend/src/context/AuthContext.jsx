import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/services';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadUser = useCallback(async () => {
    const token = localStorage.getItem('agriconnect_token');
    if (!token) {
      setUser(null);
      setLoading(false);
      return;
    }
    try {
      const res = await authApi.me();
      setUser(res.data.data);
    } catch {
      localStorage.removeItem('agriconnect_token');
      setUser(null);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadUser();
    const handleUnauthorized = () => setUser(null);
    window.addEventListener('agriconnect:unauthorized', handleUnauthorized);
    return () => window.removeEventListener('agriconnect:unauthorized', handleUnauthorized);
  }, [loadUser]);

  const login = async (email, password) => {
    const res = await authApi.login({ email, password });
    const { token, user: u } = res.data.data;
    localStorage.setItem('agriconnect_token', token);
    setUser(u);
    return u;
  };

  const register = async (payload) => {
    const res = await authApi.register(payload);
    const { token, user: u } = res.data.data;
    localStorage.setItem('agriconnect_token', token);
    setUser(u);
    return u;
  };

  const logout = async () => {
    try {
      await authApi.logout();
    } catch {
      // Stateless JWT logout proceeds client-side regardless
    }
    localStorage.removeItem('agriconnect_token');
    setUser(null);
  };

  const dashboardPath = user?.role === 'ADMIN'
    ? '/admin/dashboard'
    : user?.role === 'FARMER'
    ? '/farmer/dashboard'
    : '/buyer/dashboard';

  return (
    <AuthContext.Provider
      value={{
        user,
        loading,
        isAuthenticated: !!user,
        isAdmin: user?.role === 'ADMIN',
        isFarmer: user?.role === 'FARMER',
        isBuyer: user?.role === 'BUYER',
        dashboardPath,
        login,
        register,
        logout,
        refreshUser: loadUser,
        setUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
