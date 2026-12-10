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
  const [statusFilter, setStatusFilter] = useState('all');
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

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
      fetchTransactions(0);
    } catch (err) {
      console.error('Failed to fetch accounts', err);
    } finally {
      setLoading(false);
    }
  };

  const fetchTransactions = async (pageNum: number = 0) => {
    setLoading(true);
    try {
      const params = new URLSearchParams();
      if (filterAccount !== 'all') params.append('accountId', filterAccount);
      if (statusFilter !== 'all') params.append('status', statusFilter);
      if (searchTerm) params.append('search', searchTerm);
      params.append('page', pageNum.toString());
      params.append('size', pageSize.toString());
      const res = await api.get(`http://localhost:8084/api/transactions?${params.toString()}`);
      // res.data.data is a Page object from Spring (content, totalElements, totalPages, last)
      const pageData = res.data.data;
      setTransactions(pageData.content || pageData);
      setTotalPages(pageData.totalPages || 1);
      setTotalElements(pageData.totalElements || (pageData.content || pageData).length);
      setPage(pageNum);
    } catch (err) {
      console.error('Failed to fetch transactions', err);
    } finally {
      setLoading(false);
    }
  };

  // Re-fetch when filters change
  useEffect(() => {
    if (accounts.length > 0) {
      fetchTransactions(0);
    }
  }, [filterAccount, statusFilter, pageSize]);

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
      fetchAccounts();
      fetchTransactions(0);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Transfer failed');
    } finally {
      setTransferring(false);
    }
  };

  const getAccountLabel = (acc: Account) => `${acc.accountType} (${acc.accountNumber}) - $${acc.balance.toFixed(2)}`;
  const getAccountById = (id: string) => accounts.find((a) => a.id === id);

  if (loading && transactions.length === 0) return <div className="app-shell"><main className="main-content"><p>Loading...</p></main></div>;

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
          <div className="flex items-center justify-between mb-4" style={{ flexWrap: 'wrap', gap: '0.5rem' }}>
            <h3 className="card-title">Transaction History ({transactions.length} of {totalElements})</h3>
            <div className="flex gap-2" style={{ flexWrap: 'wrap' }}>
              <select className="form-input" style={{ width: 'auto' }} value={filterAccount} onChange={(e) => setFilterAccount(e.target.value)}>
                <option value="all">All Accounts</option>
                {accounts.map((acc) => (
                  <option key={acc.id} value={acc.id}>{acc.accountType} {acc.accountNumber}</option>
                ))}
              </select>
              <select className="form-input" style={{ width: 'auto' }} value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
                <option value="all">All Status</option>
                <option value="COMPLETED">Completed</option>
                <option value="PENDING">Pending</option>
                <option value="FAILED">Failed</option>
              </select>
              <input className="form-input" style={{ width: '180px' }} placeholder="Search by ID or amount" value={searchTerm} onChange={(e) => setSearchTerm(e.target.value)} />
              <button className="btn btn-secondary" onClick={() => fetchTransactions(0)}>Search</button>
              <select className="form-input" style={{ width: 'auto' }} value={pageSize} onChange={(e) => setPageSize(Number(e.target.value))}>
                <option value={10}>10 / page</option>
                <option value={25}>25 / page</option>
                <option value={50}>50 / page</option>
              </select>
            </div>
          </div>
          {transactions.length === 0 ? (
            <div className="empty-state">
              <p>No transactions found.</p>
              <button className="btn btn-secondary mt-4" onClick={() => { setFilterAccount('all'); setStatusFilter('all'); setSearchTerm(''); fetchTransactions(0); }}>
                Reset Filters
              </button>
            </div>
          ) : (
            <>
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
                  {transactions.map((tx) => {
                    const fromAcc = getAccountById(tx.sourceAccountId);
                    const toAcc = getAccountById(tx.targetAccountId);
                    return (
                      <tr key={tx.id}>
                        <td className="text-sm" title="Click to copy">
                          <button
                            onClick={() => { navigator.clipboard.writeText(tx.id); }}
                            style={{ background: 'none', border: 'none', cursor: 'pointer', textDecoration: 'underline', color: '#666', padding: 0 }}
                          >
                            {tx.id}
                          </button>
                        </td>
                        <td>{fromAcc ? `${fromAcc.accountType} ${fromAcc.accountNumber}` : tx.sourceAccountId.slice(0, 8)}</td>
                        <td>{toAcc ? `${toAcc.accountType} ${toAcc.accountNumber}` : tx.targetAccountId.slice(0, 8)}</td>
                        <td className={`font-semibold ${filterAccount !== 'all' && tx.sourceAccountId === filterAccount ? 'text-red-600' : filterAccount !== 'all' ? 'text-green-600' : ''}`}>
                          {filterAccount !== 'all' && tx.sourceAccountId === filterAccount ? '-' : filterAccount !== 'all' ? '+' : ''}${tx.amount.toFixed(2)}
                        </td>
                        <td><span className="badge badge-active">{tx.status}</span></td>
                        <td>{new Date(tx.createdAt).toLocaleString()}</td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
              <div className="flex items-center justify-between mt-4">
                <span className="text-sm text-muted">
                  Showing {page * pageSize + 1}–{Math.min((page + 1) * pageSize, totalElements)} of {totalElements} (Page {page + 1} of {totalPages})
                </span>
                <div className="flex gap-2">
                  <button className="btn btn-secondary" onClick={() => fetchTransactions(page - 1)} disabled={page === 0}>
                    Previous
                  </button>
                  {Array.from({ length: Math.min(totalPages, 5) }, (_, i) => {
                    const pageNum = page <= 2 ? i : (page >= totalPages - 3 ? totalPages - 5 + i : page - 2 + i);
                    if (pageNum < 0 || pageNum >= totalPages) return null;
                    return (
                      <button key={pageNum} className={`btn ${pageNum === page ? 'btn-primary' : 'btn-secondary'}`} onClick={() => fetchTransactions(pageNum)}>
                        {pageNum + 1}
                      </button>
                    );
                  })}
                  <button className="btn btn-secondary" onClick={() => fetchTransactions(page + 1)} disabled={page >= totalPages - 1}>
                    Next
                  </button>
                </div>
              </div>
            </>
          )}
        </div>
      </main>
    </div>
  );
}