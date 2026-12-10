import { createContext, useContext, useState, useEffect, type ReactNode } from 'react';
import api from '../api/axios';

export interface AuthUser {
  username: string;
  role: string;
  token: string;
  customerId: string;
}

interface AuthContextType {
  user: AuthUser | null;
  login: (token: string, username: string, role: string) => void;
  logout: () => void;
  isAuthenticated: boolean;
  isLoading: boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  const fetchCustomerId = async (token: string): Promise<string> => {
    try {
      const res = await api.get('/api/customers/me', { headers: { Authorization: `Bearer ${token}` } });
      return res.data.data.id;
    } catch {
      return '';
    }
  };

  useEffect(() => {
    const token = localStorage.getItem('token');
    const username = localStorage.getItem('username');
    const role = localStorage.getItem('role');
    const customerId = localStorage.getItem('customerId');

    if (token && username && role) {
      setUser({ token, username, role, customerId: customerId || '' });
      if (!customerId) {
        fetchCustomerId(token).then((id) => {
          if (id) {
            localStorage.setItem('customerId', id);
            setUser((prev) => (prev ? { ...prev, customerId: id } : null));
          }
        });
      }
    }
    setIsLoading(false);
  }, []);

  const login = (token: string, username: string, role: string) => {
    localStorage.setItem('token', token);
    localStorage.setItem('username', username);
    localStorage.setItem('role', role);
    setUser({ token, username, role, customerId: '' });
    fetchCustomerId(token).then((id) => {
      if (id) {
        localStorage.setItem('customerId', id);
        setUser((prev) => (prev ? { ...prev, customerId: id } : null));
      }
    });
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    localStorage.removeItem('role');
    localStorage.removeItem('customerId');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, logout, isAuthenticated: !!user, isLoading }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};