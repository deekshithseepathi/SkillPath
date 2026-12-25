import React, { createContext, useContext, useState } from 'react';
import apiClient from '../api/apiClient';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('skillpath_token'));
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('skillpath_user');
    try {
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  });

  const saveSession = (authResponse) => {
    localStorage.setItem('skillpath_token', authResponse.token);
    localStorage.setItem('skillpath_user', JSON.stringify(authResponse.user));
    setToken(authResponse.token);
    setUser(authResponse.user);
  };

  const login = async (credentials) => {
    const { data } = await apiClient.post('/auth/login', credentials);
    saveSession(data);
    return data;
  };

  const register = async (payload) => {
    const { data } = await apiClient.post('/auth/register', payload);
    saveSession(data);
    return data;
  };

  const logout = () => {
    localStorage.removeItem('skillpath_token');
    localStorage.removeItem('skillpath_user');
    setToken(null);
    setUser(null);
  };

  const updateUser = (updatedUser) => {
    localStorage.setItem('skillpath_user', JSON.stringify(updatedUser));
    setUser(updatedUser);
  };

  return (
    <AuthContext.Provider
      value={{
        token,
        user,
        isAuthenticated: Boolean(token),
        login,
        register,
        logout,
        updateUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
