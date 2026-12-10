import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';

export default function DashboardPage() {
  const { user, logout } = useAuth();
  const [greeting, setGreeting] = useState('');

  useEffect(() => {
    const hour = new Date().getHours();
    if (hour < 12) setGreeting('Good morning');
    else if (hour < 18) setGreeting('Good afternoon');
    else setGreeting('Good evening');
  }, []);

  return (
    <div className="app-shell">
      <nav className="navbar">
        <div className="navbar-inner">
          <a href="/" className="brand">
            <div className="brand-mark">G</div>
            Genuine Bank
          </a>
          <div className="nav-user">
            <span className="nav-username">{user?.username}</span>
            <span className="nav-role badge badge-customer">{user?.role}</span>
            <button onClick={logout} className="btn-signout">
              Sign out
            </button>
          </div>
        </div>
      </nav>

      <main className="main-content">
        <div className="flex items-center justify-between mb-6">
          <div>
            <h1 className="text-2xl font-semibold text-dark mb-1">{greeting}, {user?.username}</h1>
            <p className="text-muted">Welcome to your Genuine Bank dashboard.</p>
          </div>
          <div className="text-right">
            <div className="text-sm text-muted">Account Status</div>
            <div className="font-semibold text-dark">Active</div>
          </div>
        </div>

        <div className="card-grid">
          <div className="card">
            <h3 className="card-title">Profile</h3>
            <p className="card-body">View and update your personal information.</p>
            <a href="/profile" className="btn btn-secondary btn-sm" style={{ marginTop: '0.5rem' }}>Go to Profile</a>
          </div>

          <div className="card">
            <h3 className="card-title">Accounts</h3>
            <p className="card-body">View and manage your bank accounts.</p>
            <a href="/accounts" className="btn btn-secondary btn-sm" style={{ marginTop: '0.5rem' }}>Go to Accounts</a>
          </div>

          <div className="card">
            <h3 className="card-title">Transfers</h3>
            <p className="card-body">Transfer funds between accounts.</p>
            <a href="/transfers" className="btn btn-secondary btn-sm" style={{ marginTop: '0.5rem' }}>Go to Transfers</a>
          </div>

          <div className="card">
            <h3 className="card-title">Cards</h3>
            <p className="card-body">View and manage your debit and credit cards.</p>
            <a href="/cards" className="btn btn-secondary btn-sm" style={{ marginTop: '0.5rem' }}>Go to Cards</a>
          </div>

          <div className="card">
            <h3 className="card-title">Alerts</h3>
            <p className="card-body">View your notifications and account alerts.</p>
            <a href="/alerts" className="btn btn-secondary btn-sm" style={{ marginTop: '0.5rem' }}>Go to Alerts</a>
          </div>

          <div className="card">
            <h3 className="card-title">Account Status</h3>
            <p className="card-body text-success font-semibold">Active</p>
          </div>
        </div>
      </main>
    </div>
  );
}