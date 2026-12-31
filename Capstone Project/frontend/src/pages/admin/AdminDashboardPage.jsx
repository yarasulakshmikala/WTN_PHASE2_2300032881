import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Users, Package, ClipboardList, IndianRupee, ShieldAlert, UserCheck } from 'lucide-react';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, PieChart, Pie, Cell,
} from 'recharts';
import { adminApi } from '../../api/services';
import { extractError } from '../../api/client';
import { formatCurrency, formatDate } from '../../utils/format';
import { StatCard, StatusBadge, LoadingSpinner, ErrorBanner } from '../../components/UI';

const COLORS = ['#15803d', '#d97706', '#2563eb', '#7c3aed', '#0891b2', '#dc2626', '#64748b'];

export default function AdminDashboardPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    adminApi.dashboard()
      .then((r) => setData(r.data.data))
      .catch((e) => setError(extractError(e)))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;
  if (error || !data) return <ErrorBanner message={error} />;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-slate-900">Admin Dashboard</h1>
        <p className="text-sm text-slate-500">Live platform metrics, revenue summary, category statistics, and recent activity.</p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6">
        <StatCard label="Revenue" value={formatCurrency(data.totalRevenue)} icon={IndianRupee} />
        <StatCard label="Users" value={data.totalUsers} hint={`${data.totalFarmers}F / ${data.totalBuyers}B`} icon={Users} color="bg-blue-50 text-blue-700" />
        <StatCard label="Products" value={data.totalProducts} icon={Package} color="bg-emerald-50 text-emerald-700" />
        <StatCard label="Orders" value={data.totalOrders} hint={`${data.pendingOrders} pending`} icon={ClipboardList} color="bg-harvest-50 text-harvest-700" />
        <StatCard label="Pending Farms" value={data.pendingFarmerVerifications} icon={UserCheck} color="bg-purple-50 text-purple-700" />
        <StatCard label="Open Reports" value={data.openReports} icon={ShieldAlert} color="bg-red-50 text-red-600" />
      </div>

      {/* Charts */}
      <div className="grid gap-6 lg:grid-cols-2">
        <div className="card p-6">
          <h2 className="mb-4 text-base font-bold text-slate-900">Products by Category</h2>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data.categoryStats || []}>
                <XAxis dataKey="category" tick={{ fontSize: 11 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
                <Tooltip />
                <Bar dataKey="count" fill="#15803d" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card p-6">
          <h2 className="mb-4 text-base font-bold text-slate-900">Orders by Status</h2>
          <div className="h-64">
            {data.orderStatusStats?.length ? (
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie data={data.orderStatusStats} dataKey="count" nameKey="status" cx="50%" cy="50%" outerRadius={90} label>
                    {data.orderStatusStats.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            ) : (
              <div className="flex h-full items-center justify-center text-sm text-slate-400">No orders placed yet.</div>
            )}
          </div>
        </div>
      </div>

      {/* Recent Tables */}
      <div className="grid gap-6 lg:grid-cols-2">
        <div className="card p-6">
          <div className="mb-3 flex items-center justify-between">
            <h2 className="text-base font-bold text-slate-900">Recent Orders</h2>
            <Link to="/admin/orders" className="text-xs font-bold text-brand-700 hover:underline">View all →</Link>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead><tr className="border-b border-slate-100 uppercase text-slate-500"><th className="py-2 pr-2">Order</th><th className="py-2 pr-2">Buyer</th><th className="py-2 pr-2">Amount</th><th className="py-2">Status</th></tr></thead>
              <tbody className="divide-y divide-slate-100">
                {(data.recentOrders || []).map((o) => (
                  <tr key={o.id}>
                    <td className="py-2.5 pr-2 font-mono font-bold"><Link to={`/orders/${o.id}`} className="text-brand-700 hover:underline">{o.orderNumber}</Link></td>
                    <td className="py-2.5 pr-2">{o.buyerName}</td>
                    <td className="py-2.5 pr-2 font-bold">{formatCurrency(o.totalAmount)}</td>
                    <td className="py-2.5"><StatusBadge status={o.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        <div className="card p-6">
          <h2 className="mb-3 text-base font-bold text-slate-900">Recent Transactions</h2>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead><tr className="border-b border-slate-100 uppercase text-slate-500"><th className="py-2 pr-2">Reference</th><th className="py-2 pr-2">Date</th><th className="py-2 pr-2">Amount</th><th className="py-2">Status</th></tr></thead>
              <tbody className="divide-y divide-slate-100">
                {(data.recentPayments || []).map((p) => (
                  <tr key={p.id}>
                    <td className="py-2.5 pr-2 font-mono font-semibold">{p.transactionReference}</td>
                    <td className="py-2.5 pr-2 text-slate-500">{formatDate(p.createdAt)}</td>
                    <td className="py-2.5 pr-2 font-bold">{formatCurrency(p.amount)}</td>
                    <td className="py-2.5"><StatusBadge status={p.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
