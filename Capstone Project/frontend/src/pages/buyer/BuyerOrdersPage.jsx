import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ClipboardList } from 'lucide-react';
import { orderApi } from '../../api/services';
import { extractError } from '../../api/client';
import { formatCurrency, formatDate } from '../../utils/format';
import { LoadingSpinner, ErrorBanner, EmptyState, StatusBadge, Pagination } from '../../components/UI';

export default function BuyerOrdersPage() {
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = (p = page) => {
    setLoading(true);
    orderApi.getMyOrders({ page: p, size: 10 })
      .then((r) => setData(r.data.data))
      .catch((e) => setError(extractError(e)))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(page); }, [page]);

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-extrabold text-slate-900">My Orders</h1>
      <ErrorBanner message={error} onRetry={() => load(page)} />
      {data.content.length === 0 ? (
        <EmptyState icon={ClipboardList} title="No orders yet" description="Orders you place will appear here." action={<Link to="/marketplace" className="btn-primary">Start Shopping</Link>} />
      ) : (
        <div className="space-y-4">
          {data.content.map((o) => (
            <div key={o.id} className="card p-5">
              <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-100 pb-3">
                <div>
                  <p className="text-base font-extrabold text-slate-900">{o.orderNumber}</p>
                  <p className="text-xs text-slate-500">Placed on {formatDate(o.createdAt)} • {o.sellerOrders?.length || 1} farm shipment(s)</p>
                </div>
                <div className="flex flex-wrap items-center gap-2">
                  <StatusBadge status={o.overallStatus} />
                  <StatusBadge status={o.paymentStatus} />
                  <span className="ml-2 text-lg font-extrabold text-brand-800">{formatCurrency(o.totalAmount)}</span>
                </div>
              </div>
              <div className="mt-3 flex flex-wrap items-center justify-between gap-3">
                <div className="text-xs text-slate-600">
                  {o.items?.map((i) => `${i.productNameSnapshot} (${i.quantity} ${i.unitSnapshot})`).join(', ')}
                </div>
                <Link to={`/orders/${o.id}`} className="btn-secondary py-1.5 text-xs">View Details & Tracking</Link>
              </div>
            </div>
          ))}
          <Pagination page={data.page} totalPages={data.totalPages} onChange={setPage} />
        </div>
      )}
    </div>
  );
}
