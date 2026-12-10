import { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/axios';

interface Notification {
  id: string;
  customerId?: string;
  type: string;
  message: string;
  status: string;
  createdAt: string;
}

export default function AlertsPage() {
  const { user, logout } = useAuth();
  const [notifications, setNotifications] = useState<Notification[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchNotifications();
  }, []);

  const fetchNotifications = async () => {
    try {
      const res = await api.get('http://localhost:8086/api/notifications?customerId=b371d3aa-60c3-40df-a6c5-c17a9b85a8e8');
      setNotifications(res.data.data || []);
      setError('');
    } catch (err: any) {
      console.error('Failed to fetch notifications', err);
      setError(err.response?.data?.message || 'Failed to load notifications');
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div className="app-shell"><main className="main-content"><p>Loading...</p></main></div>;

  return (
    <div className="app-shell">
      <nav className="navbar">
        <div className="navbar-inner">
          <a href="/dashboard" className="brand">
            <div className="brand-mark">G</div>
            Genuine Bank
          </a>
          <div className="nav-user">
            <span className="nav-username">{user?.username}</span>
            <span className="nav-role badge badge-customer">{user?.role}</span>
            <button onClick={logout} className="btn-signout">Sign out</button>
          </div>
        </div>
      </nav>

      <main className="main-content">
        <div className="flex items-center justify-between mb-6">
          <div>
            <h1 className="text-2xl font-semibold text-dark mb-1">Alerts</h1>
            <p className="text-muted">View your notifications and account alerts.</p>
          </div>
        </div>

        {error && (
          <div className="alert alert-error mb-6">{error}</div>
        )}

        {notifications.length === 0 ? (
          <div className="empty-state">
            <p>No notifications yet.</p>
          </div>
        ) : (
          <div className="card-grid">
            {notifications.map((notification) => (
              <div className="card" key={notification.id}>
                <div className="flex items-center justify-between mb-2">
                  <h3 className="card-title">{notification.type}</h3>
                  <span className={`badge ${notification.status === 'SENT' || notification.status === 'DELIVERED' ? 'badge-active' : 'badge-locked'}`}>
                    {notification.status}
                  </span>
                </div>
                <p className="card-body mb-1">{notification.message}</p>
                {notification.createdAt && (
                  <p className="text-muted text-sm">{new Date(notification.createdAt).toLocaleString()}</p>
                )}
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}
