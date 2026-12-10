import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { authApi } from '../services/aquashareService';
import { setAccessToken, setOnUnauthorized } from '../services/api';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const clearSession = useCallback(() => {
    setAccessToken(null);
    setUser(null);
  }, []);

  useEffect(() => {
    setOnUnauthorized(clearSession);
    let mounted = true;
    const restoreSession = async () => {
      try {
        const res = await authApi.refresh();
        if (mounted && res?.accessToken) {
          setAccessToken(res.accessToken);
          setUser(res.user);
        }
      } catch {
        if (mounted) clearSession();
      } finally {
        if (mounted) setLoading(false);
      }
    };
    restoreSession();
    return () => {
      mounted = false;
    };
  }, [clearSession]);

  const login = async (credentials) => {
    const res = await authApi.login(credentials);
    setAccessToken(res.accessToken);
    setUser(res.user);
    return res.user;
  };

  const register = async (payload) => {
    const res = await authApi.register(payload);
    setAccessToken(res.accessToken);
    setUser(res.user);
    return res.user;
  };

  const logout = async () => {
    try {
      await authApi.logout();
    } finally {
      clearSession();
    }
  };

  const refreshProfile = async () => {
    const profile = await authApi.me();
    setUser(profile);
    return profile;
  };

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout, refreshProfile }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
