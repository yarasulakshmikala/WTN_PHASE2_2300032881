import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ShoppingCart, ClipboardList, Heart, MapPin, ArrowRight } from 'lucide-react';
import { orderApi, wishlistApi, userApi } from '../../api/services';
import { useAppData } from '../../context/AppDataContext';
import { formatCurrency, formatDate } from '../../utils/format';
import { StatCard, StatusBadge, LoadingSpinner } from '../../components/UI';

export default function BuyerDashboardPage() {
  const { cartCount } = useAppData();
  const [orders, setOrders] = useState([]);
  const [wishlistCount, setWishlistCount] = useState(0);
  const [addressCount, setAddressCount] = useState(0);
  const [totalOrders, setTotalOrders] = useState(0);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      orderApi.getMyOrders({ size: 5 }),
      wishlistApi.get(),
      userApi.getAddresses(),
    ])
      .then(([o, w, a]) => {
        setOrders(o.data.data?.content || []);
        setTotalOrders(o.data.data?.totalElements || 0);
        setWishlistCount((w.data.data || []).length);
        setAddressCount((a.data.data || []).length);
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-extrabold text-slate-900">Buyer Dashboard</h1>
          <p className="text-sm text-slate-500">Track your orders, manage saved items, and reorder farm-fresh produce.</p>
        </div>
        <Link to="/marketplace" className="btn-primary">Browse Marketplace <ArrowRight className="h-4 w-4" /></Link>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard label="Total Orders" value={totalOrders} icon={ClipboardList} />
        <StatCard label="Items in Cart" value={cartCount} icon={ShoppingCart} color="bg-harvest-50 text-harvest-700" />
        <StatCard label="Saved Wishlist" value={wishlistCount} icon={Heart} color="bg-red-50 text-red-600" />
        <StatCard label="Saved Addresses" value={addressCount} icon={MapPin} color="bg-blue-50 text-blue-700" />
      </div>

      <div className="card p-6">
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-lg font-bold text-slate-900">Recent Orders</h2>
          <Link to="/orders" className="text-sm font-semibold text-brand-700 hover:underline">View all →</Link>
        </div>
        {orders.length === 0 ? (
          <p className="py-8 text-center text-sm text-slate-500">You haven't placed any orders yet.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead>
                <tr className="border-b border-slate-100 text-xs uppercase text-slate-500">
                  <th className="py-2.5 pr-4">Order #</th>
                  <th className="py-2.5 pr-4">Date</th>
                  <th className="py-2.5 pr-4">Total</th>
                  <th className="py-2.5 pr-4">Status</th>
                  <th className="py-2.5 pr-4">Payment</th>
                  <th className="py-2.5 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {orders.map((o) => (
                  <tr key={o.id}>
                    <td className="py-3 pr-4 font-semibold text-slate-900">{o.orderNumber}</td>
                    <td className="py-3 pr-4 text-slate-500">{formatDate(o.createdAt)}</td>
                    <td className="py-3 pr-4 font-bold text-brand-800">{formatCurrency(o.totalAmount)}</td>
                    <td className="py-3 pr-4"><StatusBadge status={o.overallStatus} /></td>
                    <td className="py-3 pr-4"><StatusBadge status={o.paymentStatus} /></td>
                    <td className="py-3 text-right">
                      <Link to={`/orders/${o.id}`} className="text-xs font-bold text-brand-700 hover:underline">Details</Link>
                    </td>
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
