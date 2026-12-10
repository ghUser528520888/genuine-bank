import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import api from '../api/axios';

interface CustomerProfile {
  id: string;
  fullName: string;
  ssn: string;
  email: string;
  phone: string;
  street: string;
  city: string;
  state: string;
  zip: string;
  dateOfBirth: string;
}

export default function ProfilePage() {
  const { user, logout } = useAuth();
  const [profile, setProfile] = useState<CustomerProfile | null>(null);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(false);
  const [formData, setFormData] = useState({ phone: '', city: '', street: '', state: '', zip: '' });
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState('');

  useEffect(() => {
    fetchProfile();
  }, []);

  const fetchProfile = async () => {
    try {
      const res = await api.get('http://localhost:8082/api/customers/me');
      setProfile(res.data.data);
      setFormData({
        phone: res.data.data.phone,
        city: res.data.data.city,
        street: res.data.data.street,
        state: res.data.data.state,
        zip: res.data.data.zip,
      });
    } catch (err) {
      console.error('Failed to fetch profile', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSave = async () => {
    setSaving(true);
    setMessage('');
    try {
      const res = await api.put('http://localhost:8082/api/customers/me', formData);
      setProfile(res.data.data);
      setEditing(false);
      setMessage('Profile updated successfully');
    } catch (err) {
      setMessage('Failed to update profile');
    } finally {
      setSaving(false);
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
            <h1 className="text-2xl font-semibold text-dark mb-1">My Profile</h1>
            <p className="text-muted">View and update your personal information.</p>
          </div>
        </div>

        {message && (
          <div className="alert alert-success mb-6">{message}</div>
        )}

        <div className="card">
          <div className="card-grid" style={{ gridTemplateColumns: '1fr 1fr' }}>
            <div className="form-group">
              <label className="form-label">Full Name (masked)</label>
              <div className="form-input" style={{ background: '#f1f5f9' }}>{profile?.fullName}</div>
            </div>
            <div className="form-group">
              <label className="form-label">SSN (masked)</label>
              <div className="form-input" style={{ background: '#f1f5f9' }}>{profile?.ssn}</div>
            </div>
            <div className="form-group">
              <label className="form-label">Email (masked)</label>
              <div className="form-input" style={{ background: '#f1f5f9' }}>{profile?.email}</div>
            </div>
            <div className="form-group">
              <label className="form-label">Date of Birth</label>
              <div className="form-input" style={{ background: '#f1f5f9' }}>{profile?.dateOfBirth}</div>
            </div>
          </div>

          <hr style={{ margin: '1.5rem 0', border: 'none', borderTop: '1px solid #e2e8f0' }} />

          {!editing ? (
            <>
              <div className="card-grid" style={{ gridTemplateColumns: '1fr 1fr' }}>
                <div className="form-group">
                  <label className="form-label">Phone</label>
                  <div className="form-input" style={{ background: '#f1f5f9' }}>{profile?.phone}</div>
                </div>
                <div className="form-group">
                  <label className="form-label">Street</label>
                  <div className="form-input" style={{ background: '#f1f5f9' }}>{profile?.street}</div>
                </div>
                <div className="form-group">
                  <label className="form-label">City</label>
                  <div className="form-input" style={{ background: '#f1f5f9' }}>{profile?.city}</div>
                </div>
                <div className="form-group">
                  <label className="form-label">State</label>
                  <div className="form-input" style={{ background: '#f1f5f9' }}>{profile?.state}</div>
                </div>
                <div className="form-group">
                  <label className="form-label">ZIP</label>
                  <div className="form-input" style={{ background: '#f1f5f9' }}>{profile?.zip}</div>
                </div>
              </div>
              <button className="btn btn-primary mt-4" onClick={() => setEditing(true)}>
                Edit Profile
              </button>
            </>
          ) : (
            <>
              <div className="card-grid" style={{ gridTemplateColumns: '1fr 1fr' }}>
                <div className="form-group">
                  <label className="form-label">Phone</label>
                  <input className="form-input" value={formData.phone} onChange={(e) => setFormData({ ...formData, phone: e.target.value })} />
                </div>
                <div className="form-group">
                  <label className="form-label">Street</label>
                  <input className="form-input" value={formData.street} onChange={(e) => setFormData({ ...formData, street: e.target.value })} />
                </div>
                <div className="form-group">
                  <label className="form-label">City</label>
                  <input className="form-input" value={formData.city} onChange={(e) => setFormData({ ...formData, city: e.target.value })} />
                </div>
                <div className="form-group">
                  <label className="form-label">State</label>
                  <input className="form-input" value={formData.state} onChange={(e) => setFormData({ ...formData, state: e.target.value })} />
                </div>
                <div className="form-group">
                  <label className="form-label">ZIP</label>
                  <input className="form-input" value={formData.zip} onChange={(e) => setFormData({ ...formData, zip: e.target.value })} />
                </div>
              </div>
              <div className="flex gap-2 mt-4">
                <button className="btn btn-primary" onClick={handleSave} disabled={saving}>
                  {saving ? 'Saving...' : 'Save'}
                </button>
                <button className="btn btn-secondary" onClick={() => setEditing(false)}>
                  Cancel
                </button>
              </div>
            </>
          )}
        </div>
      </main>
    </div>
  );
}