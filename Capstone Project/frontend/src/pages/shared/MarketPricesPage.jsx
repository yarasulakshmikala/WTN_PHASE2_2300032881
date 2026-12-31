import { useEffect, useState } from 'react';
import { TrendingUp, AlertCircle } from 'lucide-react';
import { ResponsiveContainer, LineChart, Line, XAxis, YAxis, Tooltip, CartesianGrid, Legend } from 'recharts';
import { marketPriceApi } from '../../api/services';
import { formatCurrency, formatDate } from '../../utils/format';
import { LoadingSpinner } from '../../components/UI';

export default function MarketPricesPage() {
  const [prices, setPrices] = useState([]);
  const [crops, setCrops] = useState([]);
  const [selectedCrop, setSelectedCrop] = useState('Tomato');
  const [trend, setTrend] = useState([]);
  const [stateFilter, setStateFilter] = useState('');
  const [states, setStates] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    marketPriceApi.metadata().then((r) => {
      const m = r.data.data || {};
      setCrops(m.crops || []);
      setStates(m.states || []);
      if (m.crops?.length && !m.crops.includes('Tomato')) setSelectedCrop(m.crops[0]);
    }).catch(() => {});
  }, []);

  useEffect(() => {
    setLoading(true);
    marketPriceApi.search({ state: stateFilter || undefined, size: 50 })
      .then((r) => setPrices(r.data.data?.content || []))
      .finally(() => setLoading(false));
  }, [stateFilter]);

  useEffect(() => {
    if (!selectedCrop) return;
    marketPriceApi.trends(selectedCrop)
      .then((r) => setTrend((r.data.data || []).map((t) => ({
        date: formatDate(t.priceDate),
        min: Number(t.minPrice),
        avg: Number(t.avgPrice),
        max: Number(t.maxPrice),
      }))))
      .catch(() => setTrend([]));
  }, [selectedCrop]);

  return (
    <div className="mx-auto max-w-7xl space-y-6 px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="flex items-center gap-2 text-3xl font-extrabold text-slate-900">
            <TrendingUp className="h-7 w-7 text-brand-700" /> Crop Market Prices
          </h1>
          <p className="mt-1 text-sm text-slate-500">Compare location-wise mandi prices and track trends before listing or purchasing.</p>
        </div>
        <select className="input-field w-auto" value={stateFilter} onChange={(e) => setStateFilter(e.target.value)}>
          <option value="">All States</option>
          {states.map((s) => <option key={s} value={s}>{s}</option>)}
        </select>
      </div>

      <div className="flex items-start gap-2.5 rounded-xl border border-amber-200 bg-amber-50 px-4 py-3 text-xs font-medium text-amber-900">
        <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
        <span><strong>Sample Data Notice:</strong> Market price records tagged <code>SAMPLE</code> are illustrative demonstration data managed by admins — they are not live official government mandi feeds.</span>
      </div>

      {/* Price Trend Chart */}
      <div className="card p-6">
        <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
          <h2 className="text-lg font-bold text-slate-900">Price Trend Chart (₹ / Quintal)</h2>
          <select className="input-field w-auto py-1.5 text-sm" value={selectedCrop} onChange={(e) => setSelectedCrop(e.target.value)}>
            {crops.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
        </div>
        <div className="h-72">
          {trend.length === 0 ? (
            <div className="flex h-full items-center justify-center text-sm text-slate-400">Select a crop to view its trend data.</div>
          ) : (
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={trend}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="date" tick={{ fontSize: 12 }} />
                <YAxis tick={{ fontSize: 12 }} />
                <Tooltip />
                <Legend />
                <Line type="monotone" dataKey="min" stroke="#64748b" name="Min ₹" strokeWidth={2} />
                <Line type="monotone" dataKey="avg" stroke="#15803d" name="Avg ₹" strokeWidth={3} />
                <Line type="monotone" dataKey="max" stroke="#d97706" name="Max ₹" strokeWidth={2} />
              </LineChart>
            </ResponsiveContainer>
          )}
        </div>
      </div>

      {/* Table */}
      {loading ? <LoadingSpinner /> : (
        <div className="card overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead>
              <tr className="border-b border-slate-100 bg-slate-50 text-xs uppercase text-slate-500">
                <th className="px-4 py-3">Crop</th>
                <th className="px-4 py-3">Market</th>
                <th className="px-4 py-3">Location</th>
                <th className="px-4 py-3">Min</th>
                <th className="px-4 py-3">Avg</th>
                <th className="px-4 py-3">Max</th>
                <th className="px-4 py-3">Date</th>
                <th className="px-4 py-3">Source</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {prices.map((m) => (
                <tr key={m.id}>
                  <td className="px-4 py-3 font-bold text-slate-900">{m.cropName}</td>
                  <td className="px-4 py-3 text-slate-600">{m.marketName}</td>
                  <td className="px-4 py-3 text-slate-600">{m.district}, {m.state}</td>
                  <td className="px-4 py-3">{formatCurrency(m.minPrice)}</td>
                  <td className="px-4 py-3 font-extrabold text-brand-800">{formatCurrency(m.avgPrice)}</td>
                  <td className="px-4 py-3">{formatCurrency(m.maxPrice)}</td>
                  <td className="px-4 py-3 text-slate-500">{formatDate(m.priceDate)}</td>
                  <td className="px-4 py-3">
                    {m.sampleData
                      ? <span className="rounded-full bg-amber-100 px-2 py-0.5 text-[10px] font-bold text-amber-800">SAMPLE</span>
                      : <span className="rounded-full bg-emerald-100 px-2 py-0.5 text-[10px] font-bold text-emerald-800">ADMIN</span>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
