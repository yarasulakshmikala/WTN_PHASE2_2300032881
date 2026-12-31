import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Package, ClipboardList, IndianRupee, Star, PlusCircle } from 'lucide-react';
import { farmerApi } from '../../api/services';
import { extractError } from '../../api/client';
import { formatCurrency, formatDate } from '../../utils/format';
import { StatCard, StatusBadge, LoadingSpinner, ErrorBanner } from '../../components/UI';

export default function FarmerDashboardPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    farmerApi.getDashboard()
      .then((r) => setData(r.data.data))
      .catch((e) => setError(extractError(e)))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;
  if (error || !data) return <ErrorBanner message={error} />;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2">
            <h1 className="text-2xl font-extrabold text-slate-900">{data.farmName}</h1>
            <StatusBadge status={data.verificationStatus} />
          </div>
          <p className="text-sm text-slate-500">Manage your crop inventory, incoming suborders, and farm revenue.</p>
        </div>
        <Link to="/farmer/products/new" className="btn-primary">
          <PlusCircle className="h-4 w-4" /> Add New Product
        </Link>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard label="Delivered Revenue" value={formatCurrency(data.totalRevenue)} hint={`Active sales: ${formatCurrency(data.activeSalesTotal)}`} icon={IndianRupee} />
        <StatCard label="Product Listings" value={data.totalProducts} hint={`${data.availableProducts} in stock`} icon={Package} color="bg-blue-50 text-blue-700" />
        <StatCard label="Farmer Suborders" value={data.totalOrders} hint={`${data.pendingOrders} pending`} icon={ClipboardList} color="bg-harvest-50 text-harvest-700" />
        <StatCard label="Farm Rating" value={`${Number(data.avgRating || 0).toFixed(1)} ★`} hint={`${data.totalReviews} verified reviews`} icon={Star} color="bg-amber-50 text-amber-600" />
      </div>

      <div className="card p-6">
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-lg font-bold text-slate-900">Recent Incoming Orders</h2>
          <Link to="/farmer/orders" className="text-sm font-semibold text-brand-700 hover:underline">Manage all →</Link>
        </div>
        {data.recentOrders?.length === 0 ? (
          <p className="py-8 text-center text-sm text-slate-500">No incoming orders yet.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead>
                <tr className="border-b border-slate-100 text-xs uppercase text-slate-500">
                  <th className="py-2 pr-4">Suborder #</th>
                  <th className="py-2 pr-4">Buyer</th>
                  <th className="py-2 pr-4">Date</th>
                  <th className="py-2 pr-4">Amount</th>
                  <th className="py-2">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {data.recentOrders.map((o) => (
                  <tr key={o.sellerOrderId}>
                    <td className="py-3 pr-4 font-mono text-xs font-bold text-slate-900">{o.sellerOrderNumber}</td>
                    <td className="py-3 pr-4 text-slate-700">{o.buyerName}</td>
                    <td className="py-3 pr-4 text-slate-500">{formatDate(o.createdAt)}</td>
                    <td className="py-3 pr-4 font-bold text-brand-800">{formatCurrency(o.totalAmount)}</td>
                    <td className="py-3"><StatusBadge status={o.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
