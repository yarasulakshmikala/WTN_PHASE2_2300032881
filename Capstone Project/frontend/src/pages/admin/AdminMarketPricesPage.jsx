import { useEffect, useState } from 'react';
import { Trash2, Plus } from 'lucide-react';
import { marketPriceApi, categoryApi } from '../../api/services';
import { extractError } from '../../api/client';
import { formatCurrency, formatDate, INDIAN_STATES } from '../../utils/format';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner } from '../../components/UI';

const BLANK = { cropName: '', categoryId: '', marketName: '', district: '', state: 'Maharashtra', minPrice: '', maxPrice: '', avgPrice: '', unit: 'QUINTAL', priceDate: new Date().toISOString().slice(0, 10), sampleData: true };

export default function AdminMarketPricesPage() {
  const [prices, setPrices] = useState([]);
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState(BLANK);
  const [loading, setLoading] = useState(true);
  const toast = useToast();

  const load = () => {
    setLoading(true);
    Promise.all([marketPriceApi.search({ size: 50 }), categoryApi.listActive()])
      .then(([p, c]) => { setPrices(p.data.data?.content || []); setCategories(c.data.data || []); })
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await marketPriceApi.create({
        ...form,
        categoryId: form.categoryId ? Number(form.categoryId) : null,
        minPrice: Number(form.minPrice),
        maxPrice: Number(form.maxPrice),
        avgPrice: Number(form.avgPrice),
      });
      toast.success('Market price added.');
      setForm(BLANK);
      load();
    } catch (err) { toast.error(extractError(err)); }
  };

  const remove = async (id) => {
    try { await marketPriceApi.remove(id); toast.success('Record removed.'); load(); }
    catch (err) { toast.error(extractError(err)); }
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-extrabold text-slate-900">Manage Market Prices</h1>

      <form onSubmit={handleSubmit} className="card grid gap-3 p-5 sm:grid-cols-4">
        <input required placeholder="Crop Name" className="input-field" value={form.cropName} onChange={(e) => setForm({ ...form, cropName: e.target.value })} />
        <select className="input-field" value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: e.target.value })}>
          <option value="">Category (Optional)</option>
          {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        <input required placeholder="Mandi / Market Name" className="input-field" value={form.marketName} onChange={(e) => setForm({ ...form, marketName: e.target.value })} />
        <input required placeholder="District" className="input-field" value={form.district} onChange={(e) => setForm({ ...form, district: e.target.value })} />
        <select className="input-field" value={form.state} onChange={(e) => setForm({ ...form, state: e.target.value })}>
          {INDIAN_STATES.map((s) => <option key={s} value={s}>{s}</option>)}
        </select>
        <input required type="number" placeholder="Min ₹" className="input-field" value={form.minPrice} onChange={(e) => setForm({ ...form, minPrice: e.target.value })} />
        <input required type="number" placeholder="Avg ₹" className="input-field" value={form.avgPrice} onChange={(e) => setForm({ ...form, avgPrice: e.target.value })} />
        <input required type="number" placeholder="Max ₹" className="input-field" value={form.maxPrice} onChange={(e) => setForm({ ...form, maxPrice: e.target.value })} />
        <input required type="date" className="input-field" value={form.priceDate} onChange={(e) => setForm({ ...form, priceDate: e.target.value })} />
        <label className="flex items-center gap-2 text-xs font-semibold text-slate-600">
          <input type="checkbox" checked={form.sampleData} onChange={(e) => setForm({ ...form, sampleData: e.target.checked })} /> Sample Data
        </label>
        <button type="submit" className="btn-primary sm:col-span-2"><Plus className="h-4 w-4" /> Add Price Record</button>
      </form>

      {loading ? <LoadingSpinner /> : (
        <div className="card overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead><tr className="border-b border-slate-100 bg-slate-50 text-xs uppercase text-slate-500"><th className="px-4 py-3">Crop</th><th className="px-4 py-3">Market</th><th className="px-4 py-3">Date</th><th className="px-4 py-3">Min / Avg / Max</th><th className="px-4 py-3">Tag</th><th className="px-4 py-3 text-right">Delete</th></tr></thead>
            <tbody className="divide-y divide-slate-100">
              {prices.map((m) => (
                <tr key={m.id}>
                  <td className="px-4 py-3 font-bold">{m.cropName}</td>
                  <td className="px-4 py-3 text-slate-600">{m.marketName} ({m.district}, {m.state})</td>
                  <td className="px-4 py-3 text-slate-500">{formatDate(m.priceDate)}</td>
                  <td className="px-4 py-3 font-semibold">{formatCurrency(m.minPrice)} / <span className="text-brand-800">{formatCurrency(m.avgPrice)}</span> / {formatCurrency(m.maxPrice)}</td>
                  <td className="px-4 py-3">{m.sampleData ? <span className="rounded bg-amber-100 px-2 py-0.5 text-[10px] font-bold text-amber-800">SAMPLE</span> : <span className="rounded bg-emerald-100 px-2 py-0.5 text-[10px] font-bold text-emerald-800">ADMIN</span>}</td>
                  <td className="px-4 py-3 text-right"><button onClick={() => remove(m.id)} className="text-red-500 hover:text-red-700"><Trash2 className="h-4 w-4" /></button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
