import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { adminApi } from '../../api/services';
import { extractError } from '../../api/client';
import { formatCurrency, formatDate, ORDER_STATUSES } from '../../utils/format';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner, StatusBadge, Pagination } from '../../components/UI';

export default function AdminOrdersPage() {
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0 });
  const [page, setPage] = useState(0);
  const [status, setStatus] = useState('');
  const [loading, setLoading] = useState(true);
  const toast = useToast();

  useEffect(() => {
    setLoading(true);
    adminApi.orders({ status: status || undefined, page, size: 15 })
      .then((r) => setData(r.data.data))
      .catch((e) => toast.error(extractError(e)))
      .finally(() => setLoading(false));
  }, [page, status]);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-extrabold text-slate-900">All Platform Orders</h1>
        <select className="input-field w-auto py-1.5 text-xs" value={status} onChange={(e) => { setStatus(e.target.value); setPage(0); }}>
          <option value="">All Statuses</option>
          {ORDER_STATUSES.map((s) => <option key={s} value={s}>{s}</option>)}
        </select>
      </div>

      {loading ? <LoadingSpinner /> : (
        <div className="card overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead><tr className="border-b border-slate-100 bg-slate-50 text-xs uppercase text-slate-500"><th className="px-4 py-3">Order #</th><th className="px-4 py-3">Buyer</th><th className="px-4 py-3">Date</th><th className="px-4 py-3">Total</th><th className="px-4 py-3">Order</th><th className="px-4 py-3">Payment</th><th className="px-4 py-3 text-right">Details</th></tr></thead>
            <tbody className="divide-y divide-slate-100">
              {data.content.map((o) => (
                <tr key={o.id}>
                  <td className="px-4 py-3 font-mono text-xs font-bold">{o.orderNumber}</td>
                  <td className="px-4 py-3">{o.buyerName}</td>
                  <td className="px-4 py-3 text-slate-500">{formatDate(o.createdAt)}</td>
                  <td className="px-4 py-3 font-bold text-brand-800">{formatCurrency(o.totalAmount)}</td>
                  <td className="px-4 py-3"><StatusBadge status={o.overallStatus} /></td>
                  <td className="px-4 py-3"><StatusBadge status={o.paymentStatus} /></td>
                  <td className="px-4 py-3 text-right"><Link to={`/orders/${o.id}`} className="text-xs font-bold text-brand-700 hover:underline">View</Link></td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="p-4"><Pagination page={data.page} totalPages={data.totalPages} onChange={setPage} /></div>
        </div>
      )}
    </div>
  );
}
