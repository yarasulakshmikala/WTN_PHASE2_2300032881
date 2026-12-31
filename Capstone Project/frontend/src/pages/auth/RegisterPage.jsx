import { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { Sprout, ShoppingBag, Tractor } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { extractError } from '../../api/client';
import { INDIAN_STATES } from '../../utils/format';

export default function RegisterPage() {
  const [params] = useSearchParams();
  const initialRole = params.get('role') === 'FARMER' ? 'FARMER' : 'BUYER';

  const [form, setForm] = useState({
    role: initialRole,
    fullName: '',
    email: '',
    phone: '',
    password: '',
    buyerType: 'CONSUMER',
    businessName: '',
    farmName: '',
    state: 'Maharashtra',
    district: '',
    village: '',
    farmDescription: '',
  });
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const { register } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();

  const update = (k, v) => setForm((prev) => ({ ...prev, [k]: v }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const user = await register(form);
      toast.success('Account created successfully!');
      navigate(user.role === 'FARMER' ? '/farmer/dashboard' : '/buyer/dashboard');
    } catch (err) {
      setError(extractError(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="mx-auto max-w-2xl px-4 py-10">
      <div className="card p-7 sm:p-8">
        <div className="mb-6 text-center">
          <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-brand-700 text-white">
            <Sprout className="h-6 w-6" />
          </div>
          <h1 className="mt-4 text-2xl font-extrabold text-slate-900">Create Your AgriConnect Account</h1>
          <p className="mt-1 text-sm text-slate-500">Choose whether you want to buy produce or sell from your farm</p>
        </div>

        <div className="mb-6 grid grid-cols-2 gap-3">
          {[
            { value: 'BUYER', label: 'I am a Buyer', desc: 'Consumer, Retailer, Wholesaler', icon: ShoppingBag },
            { value: 'FARMER', label: 'I am a Farmer', desc: 'List crops & manage orders', icon: Tractor },
          ].map(({ value, label, desc, icon: Icon }) => (
            <button
              key={value}
              type="button"
              onClick={() => update('role', value)}
              className={`flex flex-col items-center rounded-2xl border-2 p-4 text-center transition ${
                form.role === value ? 'border-brand-700 bg-brand-50' : 'border-slate-200 hover:border-slate-300'
              }`}
            >
              <Icon className={`h-6 w-6 ${form.role === value ? 'text-brand-700' : 'text-slate-400'}`} />
              <span className="mt-2 text-sm font-bold text-slate-900">{label}</span>
              <span className="text-xs text-slate-500">{desc}</span>
            </button>
          ))}
        </div>

        {error && (
          <div className="mb-4 rounded-xl border border-red-200 bg-red-50 px-3.5 py-2.5 text-sm text-red-700">{error}</div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="label-text">Full Name</label>
              <input required className="input-field" value={form.fullName} onChange={(e) => update('fullName', e.target.value)} />
            </div>
            <div>
              <label className="label-text">Phone Number</label>
              <input required className="input-field" placeholder="9876543210" value={form.phone} onChange={(e) => update('phone', e.target.value)} />
            </div>
            <div>
              <label className="label-text">Email Address</label>
              <input required type="email" className="input-field" value={form.email} onChange={(e) => update('email', e.target.value)} />
            </div>
            <div>
              <label className="label-text">Password (min 8 chars)</label>
              <input required type="password" minLength={8} className="input-field" value={form.password} onChange={(e) => update('password', e.target.value)} />
            </div>
          </div>

          {form.role === 'BUYER' ? (
            <div className="grid gap-4 border-t border-slate-100 pt-4 sm:grid-cols-2">
              <div>
                <label className="label-text">Buyer Type</label>
                <select className="input-field" value={form.buyerType} onChange={(e) => update('buyerType', e.target.value)}>
                  <option value="CONSUMER">Consumer</option>
                  <option value="RETAILER">Retailer</option>
                  <option value="WHOLESALER">Wholesaler</option>
                  <option value="OTHER">Other</option>
                </select>
              </div>
              <div>
                <label className="label-text">Business Name (Optional)</label>
                <input className="input-field" value={form.businessName} onChange={(e) => update('businessName', e.target.value)} />
              </div>
            </div>
          ) : (
            <div className="space-y-4 border-t border-slate-100 pt-4">
              <div className="grid gap-4 sm:grid-cols-2">
                <div className="sm:col-span-2">
                  <label className="label-text">Farm Name *</label>
                  <input required className="input-field" value={form.farmName} onChange={(e) => update('farmName', e.target.value)} placeholder="e.g., Green Valley Organic Farm" />
                </div>
                <div>
                  <label className="label-text">State *</label>
                  <select className="input-field" value={form.state} onChange={(e) => update('state', e.target.value)}>
                    {INDIAN_STATES.map((s) => <option key={s} value={s}>{s}</option>)}
                  </select>
                </div>
                <div>
                  <label className="label-text">District *</label>
                  <input required className="input-field" value={form.district} onChange={(e) => update('district', e.target.value)} />
                </div>
                <div className="sm:col-span-2">
                  <label className="label-text">Village / Town *</label>
                  <input required className="input-field" value={form.village} onChange={(e) => update('village', e.target.value)} />
                </div>
                <div className="sm:col-span-2">
                  <label className="label-text">About Your Farm</label>
                  <textarea rows={3} className="input-field" value={form.farmDescription} onChange={(e) => update('farmDescription', e.target.value)} />
                </div>
              </div>
            </div>
          )}

          <button type="submit" disabled={submitting} className="btn-primary w-full py-3">
            {submitting ? 'Creating Account...' : 'Create Account'}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-500">
          Already registered? <Link to="/login" className="font-bold text-brand-700 hover:underline">Log in</Link>
        </p>
      </div>
    </div>
  );
}
