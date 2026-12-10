import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import api from '../api/axios';

interface Account {
  id: string;
  accountNumber: string;
  accountType: string;
  balance: number;
}

interface Transaction {
  id: string;
  sourceAccountId: string;
  targetAccountId: string;
  amount: number;
  type: string;
  status: string;
  createdAt: string;
  description?: string;
}

export default function TransfersPage() {
  const { user, logout } = useAuth();
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [sourceId, setSourceId] = useState('');
  const [targetId, setTargetId] = useState('');
  const [amount, setAmount] = useState('');
  const [transferring, setTransferring] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [filterAccount, setFilterAccount] = useState('all');
  const [searchTerm, setSearchTerm] = useState('');
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(true);
  const [loadingMore, setLoadingMore] = useState(false);

  useEffect(() => {
    fetchAccounts();
  }, []);

  const fetchAccounts = async () => {
    try {
      const res = await api.get('http://localhost:8083/api/accounts?customerId=b371d3aa-60c3-40df-a6c5-c17a9b85a8e8');
      setAccounts(res.data.data);
      if (res.data.data.length > 0) {
        setSourceId(res.data.data[0].id);
        if (res.data.data.length > 1) setTargetId(res.data.data[1].id);
      }
      fetchHistory(res.data.data, 0, false);
    } catch (err) {
      console.error('Failed to fetch accounts', err);
    } finally {
      setLoading(false);
    }
  };

  const fetchHistory = async (accountsList: Account[], pageNum: number = 0, append: boolean = false) => {
    if (accountsList.length === 0) return;
    if (pageNum === 0) setLoading(true);
    else setLoadingMore(true);
    try {
      const allTxns: Transaction[] = [];
      for (const acc of accountsList) {
        const res = await api.get(`http://localhost:8084/api/transactions?accountId=${acc.id}&page=${pageNum}&size=10`);
        const txns = res.data.data.content || res.data.data;
        allTxns.push(...txns);
      }
      const seen = new Set<string>();
      const unique = allTxns.filter((t) => {
        if (seen.has(t.id)) return false;
        seen.add(t.id);
        return true;
      });
      unique.sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());
      if (append) {
        setTransactions((prev) => {
          const existingIds = new Set(prev.map((t) => t.id));
          const newUnique = unique.filter((t) => !existingIds.has(t.id));
          return [...prev, ...newUnique];
        });
      } else {
        setTransactions(unique);
      }
      setHasMore(allTxns.length >= 10);
      setPage(pageNum);
    } catch (err) {
      console.error('Failed to fetch transactions', err);
    } finally {
      setLoading(false);
      setLoadingMore(false);
    }
  };

  const handleTransfer = async () => {
    if (!sourceId || !targetId || !amount) {
      setError('Please fill in all fields');
      return;
    }
    if (sourceId === targetId) {
      setError('Source and target must be different accounts');
      return;
    }
    setTransferring(true);
    setMessage('');
    setError('');
    try {
      await api.post('http://localhost:8084/api/transactions/transfers', {
        sourceAccountId: sourceId,
        targetAccountId: targetId,
        amount: parseFloat(amount),
        idempotencyKey: `transfer-${Date.now()}`,
      });
      setMessage('Transfer completed successfully');
      setAmount('');
      fetchAccounts(); // refresh balances
      fetchHistory(accounts, 0, false);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Transfer failed');
    } finally {
      setTransferring(false);
    }
  };

  const getAccountLabel = (acc: Account) => `${acc.accountType} (${acc.accountNumber}) - $${acc.balance.toFixed(2)}`;
  const getAccountById = (id: string) => accounts.find((a) => a.id === id);

  const filteredTransactions = transactions.filter((tx) => {
    const matchesAccount = filterAccount === 'all' || tx.sourceAccountId === filterAccount || tx.targetAccountId === filterAccount;
    const matchesSearch = searchTerm === '' || tx.id.toLowerCase().includes(searchTerm.toLowerCase()) || tx.amount.toString().includes(searchTerm);
    return matchesAccount && matchesSearch;
  });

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
            <h1 className="text-2xl font-semibold text-dark mb-1">Transfers</h1>
            <p className="text-muted">Transfer funds between your accounts.</p>
          </div>
        </div>

        {message && (
          <div className="alert alert-success mb-6">{message}</div>
        )}
        {error && (
          <div className="alert alert-error mb-6">{error}</div>
        )}

        <div className="card mb-6">
          <h3 className="card-title mb-4">New Transfer</h3>
          <div className="card-grid" style={{ gridTemplateColumns: '1fr 1fr 1fr' }}>
            <div className="form-group">
              <label className="form-label">From Account</label>
              <select className="form-input" value={sourceId} onChange={(e) => setSourceId(e.target.value)}>
                {accounts.map((acc) => (
                  <option key={acc.id} value={acc.id}>{getAccountLabel(acc)}</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">To Account</label>
              <select className="form-input" value={targetId} onChange={(e) => setTargetId(e.target.value)}>
                {accounts.map((acc) => (
                  <option key={acc.id} value={acc.id}>{getAccountLabel(acc)}</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Amount</label>
              <input className="form-input" type="number" value={amount} onChange={(e) => setAmount(e.target.value)} placeholder="0.00" />
            </div>
          </div>
          <button className="btn btn-primary mt-4" onClick={handleTransfer} disabled={transferring}>
            {transferring ? 'Transferring...' : 'Transfer'}
          </button>
        </div>

        <div className="card">
          <div className="flex items-center justify-between mb-4">
            <h3 className="card-title">Transaction History ({filteredTransactions.length} of {transactions.length})</h3>
            <div className="flex gap-2">
              <select className="form-input" style={{ width: 'auto' }} value={filterAccount} onChange={(e) => setFilterAccount(e.target.value)}>
                <option value="all">All Accounts</option>
                {accounts.map((acc) => (
                  <option key={acc.id} value={acc.id}>{acc.accountType} {acc.accountNumber}</option>
                ))}
              </select>
              <input className="form-input" style={{ width: '200px' }} placeholder="Search by ID or amount" value={searchTerm} onChange={(e) => setSearchTerm(e.target.value)} />
            </div>
          </div>
          {filteredTransactions.length === 0 ? (
            <div className="empty-state">
              <p>No transactions found.</p>
            </div>
          ) : (
            <table className="table">
              <thead>
                <tr>
                  <th>Transaction ID</th>
                  <th>From</th>
                  <th>To</th>
                  <th>Amount</th>
                  <th>Status</th>
                  <th>Date</th>
                </tr>
              </thead>
              <tbody>
                {filteredTransactions.map((tx) => {
                  const fromAcc = getAccountById(tx.sourceAccountId);
                  const toAcc = getAccountById(tx.targetAccountId);
                  return (
                    <tr key={tx.id}>
                      <td className="text-sm text-muted">{tx.id.slice(0, 8)}...</td>
                      <td>{fromAcc ? `${fromAcc.accountType} ${fromAcc.accountNumber}` : tx.sourceAccountId.slice(0, 8)}</td>
                      <td>{toAcc ? `${toAcc.accountType} ${toAcc.accountNumber}` : tx.targetAccountId.slice(0, 8)}</td>
                      <td className="font-semibold">${tx.amount.toFixed(2)}</td>
                      <td><span className="badge badge-active">{tx.status}</span></td>
                      <td>{new Date(tx.createdAt).toLocaleString()}</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          )}
          {hasMore && transactions.length > 0 && (
            <div style={{ textAlign: 'center', marginTop: '1rem' }}>
              <button className="btn btn-secondary" onClick={() => fetchHistory(accounts, page + 1, true)} disabled={loadingMore}>
                {loadingMore ? 'Loading...' : 'Load More'}
              </button>
            </div>
          )}
        </div>
      </main>
    </div>
  );
}