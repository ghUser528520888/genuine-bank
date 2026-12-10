import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import api from '../api/axios';

interface Account {
  id: string;
  accountNumber: string;
  accountType: string;
  balance: number;
  version: number;
}

export default function AccountsPage() {
  const { user, logout } = useAuth();
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [loading, setLoading] = useState(true);
  const [showCreate, setShowCreate] = useState(false);
  const [customerId, setCustomerId] = useState('');
  const [newType, setNewType] = useState('CHECKING');
  const [newDeposit, setNewDeposit] = useState('0');
  const [creating, setCreating] = useState(false);

  useEffect(() => {
    fetchAccounts();
  }, []);

  const fetchAccounts = async () => {
    try {
      // Use a default customerId for now - in production this comes from user context
      const res = await api.get('http://localhost:8083/api/accounts?customerId=b371d3aa-60c3-40df-a6c5-c17a9b85a8e8');
      setAccounts(res.data.data);
    } catch (err) {
      console.error('Failed to fetch accounts', err);
    } finally {
      setLoading(false);
    }
  };

  const handleCreate = async () => {
    setCreating(true);
    try {
      await api.post('http://localhost:8083/api/accounts', {
        customerId: 'b371d3aa-60c3-40df-a6c5-c17a9b85a8e8',
        accountType: newType,
        initialDeposit: parseFloat(newDeposit),
      });
      setShowCreate(false);
      fetchAccounts();
    } catch (err) {
      console.error('Failed to create account', err);
    } finally {
      setCreating(false);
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
            <h1 className="text-2xl font-semibold text-dark mb-1">My Accounts</h1>
            <p className="text-muted">View and manage your bank accounts.</p>
          </div>
          <button className="btn btn-primary" onClick={() => setShowCreate(!showCreate)}>
            {showCreate ? 'Cancel' : 'New Account'}
          </button>
        </div>

        {showCreate && (
          <div className="card mb-6">
            <h3 className="card-title mb-4">Create New Account</h3>
            <div className="card-grid" style={{ gridTemplateColumns: '1fr 1fr 1fr' }}>
              <div className="form-group">
                <label className="form-label">Account Type</label>
                <select className="form-input" value={newType} onChange={(e) => setNewType(e.target.value)}>
                  <option value="CHECKING">Checking</option>
                  <option value="SAVINGS">Savings</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Initial Deposit</label>
                <input className="form-input" type="number" value={newDeposit} onChange={(e) => setNewDeposit(e.target.value)} />
              </div>
            </div>
            <button className="btn btn-primary mt-4" onClick={handleCreate} disabled={creating}>
              {creating ? 'Creating...' : 'Create Account'}
            </button>
          </div>
        )}

        {accounts.length === 0 ? (
          <div className="empty-state">
            <p>No accounts yet. Create your first account!</p>
          </div>
        ) : (
          <div className="card-grid">
            {accounts.map((acc) => (
              <div className="card" key={acc.id}>
                <div className="flex items-center justify-between mb-2">
                  <h3 className="card-title">{acc.accountType}</h3>
                  <span className="badge badge-active">Active</span>
                </div>
                <p className="text-muted text-sm mb-1">Account: {acc.accountNumber}</p>
                <p className="text-2xl font-semibold text-dark">${acc.balance.toFixed(2)}</p>
                <p className="text-sm text-muted mt-2">Version: {acc.version}</p>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}