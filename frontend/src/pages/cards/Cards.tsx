import { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/axios';

interface Card {
  id: string;
  cardNumber: string;
  cardType: string;
  status: string;
}

export default function CardsPage() {
  const { user, logout } = useAuth();
  const [cards, setCards] = useState<Card[]>([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    fetchCards();
  }, []);

  const fetchCards = async () => {
    try {
      const res = await api.get('http://localhost:8085/api/cards?customerId=b371d3aa-60c3-40df-a6c5-c17a9b85a8e8');
      setCards(res.data.data);
    } catch (err) {
      console.error('Failed to fetch cards', err);
    } finally {
      setLoading(false);
    }
  };

  const handleToggle = async (card: Card) => {
    const action = card.status === 'ACTIVE' ? 'lock' : 'unlock';
    try {
      await api.put(`http://localhost:8085/api/cards/${card.id}/${action}`);
      setMessage(`Card ${action}ed`);
      setError('');
      fetchCards();
    } catch (err: any) {
      setError(err.response?.data?.message || `${action} failed`);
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
            <h1 className="text-2xl font-semibold text-dark mb-1">My Cards</h1>
            <p className="text-muted">View and manage your debit and credit cards.</p>
          </div>
        </div>

        {message && (
          <div className="alert alert-success mb-6">{message}</div>
        )}
        {error && (
          <div className="alert alert-error mb-6">{error}</div>
        )}

        {cards.length === 0 ? (
          <div className="empty-state">
            <p>No cards yet.</p>
          </div>
        ) : (
          <div className="card-grid">
            {cards.map((card) => (
              <div className="card" key={card.id}>
                <div className="flex items-center justify-between mb-2">
                  <h3 className="card-title">{card.cardType}</h3>
                  <span className={`badge ${card.status === 'ACTIVE' ? 'badge-active' : 'badge-locked'}`}>
                    {card.status}
                  </span>
                </div>
                <p className="text-muted text-sm mb-1">Card: {card.cardNumber}</p>
                <button className="btn btn-primary mt-2 w-full" onClick={() => handleToggle(card)} disabled={loading}>
                  {card.status === 'ACTIVE' ? 'Lock Card' : 'Unlock Card'}
                </button>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}
