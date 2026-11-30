import React, { createContext, useContext, useState, useEffect } from 'react';
import { UserProfile, RoleCode } from '../types';
import { authApi } from '../api/auth';

interface AuthContextType {
  user: UserProfile | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (username: string, password: string) => Promise<void>;
  logout: () => Promise<void>;
  hasRole: (role: RoleCode) => boolean;
  hasAnyRole: (roles: RoleCode[]) => boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<UserProfile | null>(() => {
    const saved = localStorage.getItem('sms_user');
    return saved ? JSON.parse(saved) : null;
  });
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('sms_access_token');
    if (!token) {
      setUser(null);
      setIsLoading(false);
      return;
    }

    authApi
      .getMe()
      .then((res) => {
        if (res.success && res.data) {
          setUser(res.data);
          localStorage.setItem('sms_user', JSON.stringify(res.data));
        } else {
          setUser(null);
          localStorage.removeItem('sms_user');
          localStorage.removeItem('sms_access_token');
          localStorage.removeItem('sms_refresh_token');
        }
      })
      .catch(() => {
        setUser(null);
        localStorage.removeItem('sms_user');
        localStorage.removeItem('sms_access_token');
        localStorage.removeItem('sms_refresh_token');
      })
      .finally(() => {
        setIsLoading(false);
      });
  }, []);

  const login = async (username: string, password: string) => {
    const res = await authApi.login({ username, password });
    if (res.success && res.data) {
      localStorage.setItem('sms_access_token', res.data.accessToken);
      localStorage.setItem('sms_refresh_token', res.data.refreshToken);
      localStorage.setItem('sms_user', JSON.stringify(res.data.user));
      setUser(res.data.user);
    } else {
      throw new Error(res.messageKh || 'ការចូលប្រព័ន្ធបរាជ័យ');
    }
  };

  const logout = async () => {
    try {
      await authApi.logout();
    } catch {
      // Ignore error on logout
    } finally {
      localStorage.removeItem('sms_access_token');
      localStorage.removeItem('sms_refresh_token');
      localStorage.removeItem('sms_user');
      setUser(null);
      window.location.href = '/login';
    }
  };

  const hasRole = (role: RoleCode): boolean => {
    if (!user || !user.roles) return false;
    return user.roles.includes(role);
  };

  const hasAnyRole = (roles: RoleCode[]): boolean => {
    if (!user || !user.roles) return false;
    return roles.some((r) => user.roles.includes(r));
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: !!user,
        isLoading,
        login,
        logout,
        hasRole,
        hasAnyRole,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
