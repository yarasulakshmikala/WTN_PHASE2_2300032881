import { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { authApi } from '../../api/services';
import { extractError } from '../../api/client';
import { useToast } from '../../context/ToastContext';

export default function ResetPasswordPage() {
  const [params] = useSearchParams();
  const [token, setToken] = useState(params.get('token') || '');
  const [newPassword, setNewPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const toast = useToast();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (newPassword !== confirm) {
      setError('Passwords do not match.');
      return;
    }
    setLoading(true);
    try {
      await authApi.resetPassword({ token: token.trim(), newPassword });
      toast.success('Password reset successfully. Please log in.');
      navigate('/login');
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="mx-auto max-w-md px-4 py-12">
      <div className="card p-7">
        <h1 className="text-2xl font-extrabold text-slate-900">Reset Password</h1>
        <p className="mt-1 text-sm text-slate-500">Enter your reset token and choose a new password.</p>
        {error && <div className="mt-4 rounded-xl bg-red-50 p-3 text-sm text-red-700">{error}</div>}
        <form onSubmit={handleSubmit} className="mt-5 space-y-4">
          <div>
            <label className="label-text">Reset Token</label>
            <input required value={token} onChange={(e) => setToken(e.target.value)} className="input-field font-mono text-xs" />
          </div>
          <div>
            <label className="label-text">New Password</label>
            <input type="password" required minLength={8} value={newPassword} onChange={(e) => setNewPassword(e.target.value)} className="input-field" />
          </div>
          <div>
            <label className="label-text">Confirm New Password</label>
            <input type="password" required minLength={8} value={confirm} onChange={(e) => setConfirm(e.target.value)} className="input-field" />
          </div>
          <button disabled={loading} className="btn-primary w-full">{loading ? 'Updating...' : 'Reset Password'}</button>
        </form>
        <p className="mt-5 text-center text-sm">
          <Link to="/login" className="font-semibold text-brand-700 hover:underline">Back to Login</Link>
        </p>
      </div>
    </div>
  );
}
