import { useEffect, useState } from 'react';
import { MapPin, Plus, Trash2, Check } from 'lucide-react';
import { userApi } from '../../api/services';
import { extractError } from '../../api/client';
import { INDIAN_STATES } from '../../utils/format';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner } from '../../components/UI';

const BLANK = { label: 'Home', recipientName: '', phone: '', addressLine1: '', addressLine2: '', villageOrCity: '', district: '', state: 'Maharashtra', pincode: '', default: false };

export default function AddressManagementPage() {
  const [addresses, setAddresses] = useState([]);
  const [form, setForm] = useState(BLANK);
  const [editingId, setEditingId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [loading, setLoading] = useState(true);
  const toast = useToast();

  const load = () => {
    setLoading(true);
    userApi.getAddresses().then((r) => setAddresses(r.data.data || [])).finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingId) {
        await userApi.updateAddress(editingId, form);
        toast.success('Address updated.');
      } else {
        await userApi.createAddress(form);
        toast.success('Address added.');
      }
      setForm(BLANK);
      setEditingId(null);
      setShowForm(false);
      load();
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const setDefault = async (id) => {
    try { await userApi.setDefaultAddress(id); toast.success('Default address updated.'); load(); }
    catch (err) { toast.error(extractError(err)); }
  };

  const remove = async (id) => {
    try { await userApi.deleteAddress(id); toast.success('Address deleted.'); load(); }
    catch (err) { toast.error(extractError(err)); }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-extrabold text-slate-900">Saved Delivery Addresses</h1>
        <button onClick={() => { setForm(BLANK); setEditingId(null); setShowForm(!showForm); }} className="btn-primary">
          <Plus className="h-4 w-4" /> Add Address
        </button>
      </div>

      {showForm && (
        <form onSubmit={handleSubmit} className="card grid gap-4 p-6 sm:grid-cols-2">
          <div><label className="label-text">Label</label><input required className="input-field" value={form.label} onChange={(e) => setForm({ ...form, label: e.target.value })} /></div>
          <div><label className="label-text">Recipient Name</label><input required className="input-field" value={form.recipientName} onChange={(e) => setForm({ ...form, recipientName: e.target.value })} /></div>
          <div><label className="label-text">Phone</label><input required className="input-field" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} /></div>
          <div><label className="label-text">Pincode</label><input required className="input-field" value={form.pincode} onChange={(e) => setForm({ ...form, pincode: e.target.value })} /></div>
          <div className="sm:col-span-2"><label className="label-text">Address Line 1</label><input required className="input-field" value={form.addressLine1} onChange={(e) => setForm({ ...form, addressLine1: e.target.value })} /></div>
          <div className="sm:col-span-2"><label className="label-text">Address Line 2</label><input className="input-field" value={form.addressLine2} onChange={(e) => setForm({ ...form, addressLine2: e.target.value })} /></div>
          <div><label className="label-text">Village / City</label><input required className="input-field" value={form.villageOrCity} onChange={(e) => setForm({ ...form, villageOrCity: e.target.value })} /></div>
          <div><label className="label-text">District</label><input required className="input-field" value={form.district} onChange={(e) => setForm({ ...form, district: e.target.value })} /></div>
          <div>
            <label className="label-text">State</label>
            <select className="input-field" value={form.state} onChange={(e) => setForm({ ...form, state: e.target.value })}>
              {INDIAN_STATES.map((s) => <option key={s} value={s}>{s}</option>)}
            </select>
          </div>
          <label className="flex items-center gap-2 self-end pb-2.5 text-sm font-semibold text-slate-700">
            <input type="checkbox" checked={form.default} onChange={(e) => setForm({ ...form, default: e.target.checked })} /> Set as default
          </label>
          <div className="flex gap-2 sm:col-span-2">
            <button type="submit" className="btn-primary">{editingId ? 'Save Changes' : 'Save Address'}</button>
            <button type="button" onClick={() => setShowForm(false)} className="btn-secondary">Cancel</button>
          </div>
        </form>
      )}

      <div className="grid gap-4 sm:grid-cols-2">
        {addresses.map((a) => (
          <div key={a.id} className="card p-5">
            <div className="flex items-start justify-between">
              <div className="flex items-center gap-2">
                <MapPin className="h-4 w-4 text-brand-700" />
                <span className="font-bold text-slate-900">{a.label}</span>
                {a.default && <span className="rounded-full bg-brand-50 px-2 py-0.5 text-[10px] font-bold text-brand-800">Default</span>}
              </div>
              <button onClick={() => remove(a.id)} className="text-red-500 hover:text-red-700"><Trash2 className="h-4 w-4" /></button>
            </div>
            <p className="mt-2 text-sm font-semibold text-slate-800">{a.recipientName}</p>
            <p className="text-sm text-slate-600">{a.addressLine1}{a.addressLine2 ? `, ${a.addressLine2}` : ''}</p>
            <p className="text-sm text-slate-600">{a.villageOrCity}, {a.district}, {a.state} - {a.pincode}</p>
            <p className="mt-1 text-xs text-slate-500">Phone: {a.phone}</p>
            <div className="mt-3 flex gap-2">
              <button onClick={() => { setForm({ ...a }); setEditingId(a.id); setShowForm(true); }} className="btn-secondary py-1 text-xs">Edit</button>
              {!a.default && <button onClick={() => setDefault(a.id)} className="btn-secondary py-1 text-xs"><Check className="h-3 w-3" /> Set Default</button>}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
