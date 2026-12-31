import { useState } from 'react';
import { Link } from 'react-router-dom';
import { authApi } from '../../api/services';
import { extractError } from '../../api/client';

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await authApi.forgotPassword(email.trim());
      setResult(res.data.data);
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="mx-auto max-w-md px-4 py-12">
      <div className="card p-7">
        <h1 className="text-2xl font-extrabold text-slate-900">Forgot Password</h1>
        <p className="mt-1 text-sm text-slate-500">Enter your email address to generate a password reset token.</p>
        {error && <div className="mt-4 rounded-xl bg-red-50 p-3 text-sm text-red-700">{error}</div>}
        {result ? (
          <div className="mt-5 space-y-3 rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-900">
            <p className="font-semibold">{result.message}</p>
            {result.demoResetToken && (
              <div className="space-y-2 rounded-lg bg-white p-3 text-xs text-slate-700">
                <p className="font-bold text-amber-700">Demo Mode Token (no SMTP configured):</p>
                <code className="block break-all rounded bg-slate-100 p-2">{result.demoResetToken}</code>
                <Link to={`/reset-password?token=${encodeURIComponent(result.demoResetToken)}`} className="btn-primary mt-2 w-full text-xs">
                  Proceed to Reset Password →
                </Link>
              </div>
            )}
          </div>
        ) : (
          <form onSubmit={handleSubmit} className="mt-5 space-y-4">
            <div>
              <label className="label-text">Email</label>
              <input type="email" required value={email} onChange={(e) => setEmail(e.target.value)} className="input-field" />
            </div>
            <button disabled={loading} className="btn-primary w-full">{loading ? 'Generating...' : 'Send Reset Link'}</button>
          </form>
        )}
        <p className="mt-5 text-center text-sm text-slate-500">
          <Link to="/login" className="font-semibold text-brand-700 hover:underline">← Back to Login</Link>
        </p>
      </div>
    </div>
  );
}
