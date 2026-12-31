import { useEffect, useState } from 'react';
import { adminApi, reportApi } from '../../api/services';
import { extractError } from '../../api/client';
import { formatCurrency, prettyEnum } from '../../utils/format';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner, StatusBadge } from '../../components/UI';

export default function AdminProductsPage() {
  const [tab, setTab] = useState('products');
  const [products, setProducts] = useState([]);
  const [reviews, setReviews] = useState([]);
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const toast = useToast();

  const load = () => {
    setLoading(true);
    const p = tab === 'products'
      ? adminApi.products({ size: 30 }).then((r) => setProducts(r.data.data?.content || []))
      : tab === 'reviews'
      ? adminApi.reviews({ size: 30 }).then((r) => setReviews(r.data.data?.content || []))
      : reportApi.list({ size: 30 }).then((r) => setReports(r.data.data?.content || []));
    p.catch((e) => toast.error(extractError(e))).finally(() => setLoading(false));
  };

  useEffect(load, [tab]);

  const moderateProduct = async (id, status) => {
    try { await adminApi.moderateProduct(id, status, `Moderated: ${status}`); toast.success(`Product marked ${status}.`); load(); }
    catch (e) { toast.error(extractError(e)); }
  };

  const moderateReview = async (id, status) => {
    try { await adminApi.moderateReview(id, status, `Moderated: ${status}`); toast.success(`Review marked ${status}.`); load(); }
    catch (e) { toast.error(extractError(e)); }
  };

  const resolveReport = async (id, status) => {
    try { await reportApi.resolve(id, { status, adminNotes: `Handled: ${status}` }); toast.success(`Report ${status}.`); load(); }
    catch (e) { toast.error(extractError(e)); }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-extrabold text-slate-900">Moderation Console</h1>
        <div className="flex gap-2">
          {['products', 'reviews', 'reports'].map((t) => (
            <button key={t} onClick={() => setTab(t)} className={tab === t ? 'btn-primary py-1.5 text-xs capitalize' : 'btn-secondary py-1.5 text-xs capitalize'}>{t}</button>
          ))}
        </div>
      </div>

      {loading ? <LoadingSpinner /> : tab === 'products' ? (
        <div className="card overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead><tr className="border-b border-slate-100 bg-slate-50 text-xs uppercase text-slate-500"><th className="px-4 py-3">Product</th><th className="px-4 py-3">Farm</th><th className="px-4 py-3">Price</th><th className="px-4 py-3">Status</th><th className="px-4 py-3 text-right">Moderate</th></tr></thead>
            <tbody className="divide-y divide-slate-100">
              {products.map((p) => (
                <tr key={p.id}>
                  <td className="px-4 py-3 font-bold text-slate-900">{p.name}</td>
                  <td className="px-4 py-3 text-slate-600">{p.farmName}</td>
                  <td className="px-4 py-3 font-bold">{formatCurrency(p.pricePerUnit)} / {prettyEnum(p.unit)}</td>
                  <td className="px-4 py-3"><StatusBadge status={p.moderationStatus} /></td>
                  <td className="px-4 py-3 text-right space-x-2">
                    <button onClick={() => moderateProduct(p.id, 'ACTIVE')} className="btn-primary py-1 text-xs">Approve</button>
                    <button onClick={() => moderateProduct(p.id, 'HIDDEN')} className="btn-secondary py-1 text-xs">Hide</button>
                    <button onClick={() => moderateProduct(p.id, 'REJECTED')} className="btn-danger py-1 text-xs">Reject</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : tab === 'reviews' ? (
        <div className="space-y-3">
          {reviews.map((r) => (
            <div key={r.id} className="card flex flex-wrap items-center justify-between gap-4 p-4">
              <div>
                <p className="text-sm font-bold">{r.buyerName} on {r.productName} ({r.rating} ★)</p>
                <p className="text-sm text-slate-600">{r.comment}</p>
              </div>
              <div className="flex items-center gap-2">
                <StatusBadge status={r.status} />
                <button onClick={() => moderateReview(r.id, 'VISIBLE')} className="btn-secondary py-1 text-xs">Show</button>
                <button onClick={() => moderateReview(r.id, 'REMOVED')} className="btn-danger py-1 text-xs">Remove</button>
              </div>
            </div>
          ))}
        </div>
      ) : (
        <div className="space-y-3">
          {reports.map((rep) => (
            <div key={rep.id} className="card flex flex-wrap items-center justify-between gap-4 p-4">
              <div>
                <p className="text-sm font-bold">{rep.productName} — <span className="text-red-600">{rep.reason}</span></p>
                <p className="text-xs text-slate-500">Reported by {rep.reporterName}</p>
              </div>
              <div className="flex items-center gap-2">
                <StatusBadge status={rep.status} />
                <button onClick={() => resolveReport(rep.id, 'RESOLVED')} className="btn-primary py-1 text-xs">Resolve</button>
                <button onClick={() => resolveReport(rep.id, 'DISMISSED')} className="btn-secondary py-1 text-xs">Dismiss</button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
