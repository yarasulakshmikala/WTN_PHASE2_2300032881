import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Truck, CreditCard, MapPin } from 'lucide-react';
import { orderApi, paymentApi } from '../../api/services';
import { extractError } from '../../api/client';
import { formatCurrency, formatDateTime, prettyEnum } from '../../utils/format';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner, ErrorBanner, StatusBadge, ConfirmModal } from '../../components/UI';

export default function OrderDetailsPage() {
  const { id } = useParams();
  const [order, setOrder] = useState(null);
  const [payments, setPayments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [cancelOpen, setCancelOpen] = useState(false);
  const { isBuyer, isAdmin } = useAuth();
  const toast = useToast();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const oRes = await orderApi.getById(id);
      setOrder(oRes.data.data);
      if (isBuyer || isAdmin) {
        const pRes = await paymentApi.getOrderPayments(id);
        setPayments(pRes.data.data || []);
      }
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [id]);

  const handleCancel = async () => {
    try {
      await orderApi.cancel(order.id, 'Cancelled by buyer via order details.');
      toast.success('Order cancelled and stock restored.');
      setCancelOpen(false);
      load();
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const handleRetryPayment = async () => {
    try {
      const init = await paymentApi.initiate(order.id);
      const payment = init.data.data;
      await paymentApi.verify(payment.id, { simulateSuccess: true });
      toast.success('Simulated online payment confirmed!');
      load();
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  if (loading) return <LoadingSpinner />;
  if (error || !order) return <ErrorBanner message={error || 'Order not found.'} onRetry={load} />;

  const canCancel = (isBuyer || isAdmin) && ['PENDING', 'CONFIRMED'].includes(order.overallStatus);
  const canRetryPay = isBuyer && order.overallStatus !== 'CANCELLED' && ['UNPAID', 'PENDING', 'FAILED'].includes(order.paymentStatus) && order.paymentMethod === 'ONLINE_SIMULATED';

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-extrabold text-slate-900">Order {order.orderNumber}</h1>
          <p className="text-sm text-slate-500">Placed {formatDateTime(order.createdAt)}</p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <StatusBadge status={order.overallStatus} />
          <StatusBadge status={order.paymentStatus} />
          {canRetryPay && (
            <button onClick={handleRetryPayment} className="btn-primary py-1.5 text-xs">
              <CreditCard className="h-3.5 w-3.5" /> Pay Now (Simulated)
            </button>
          )}
          {canCancel && (
            <button onClick={() => setCancelOpen(true)} className="btn-danger py-1.5 text-xs">Cancel Order</button>
          )}
        </div>
      </div>

      {/* Seller-wise suborders */}
      <div className="space-y-4">
        {order.sellerOrders?.map((so) => (
          <div key={so.id} className="card p-5">
            <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-100 pb-3">
              <div>
                <p className="text-sm font-extrabold text-slate-900">{so.farmName} <span className="font-mono text-xs text-slate-400">({so.sellerOrderNumber})</span></p>
                {so.trackingNumber && (
                  <p className="mt-0.5 text-xs text-slate-500">
                    {so.transportPartner} • Tracking: <span className="font-mono font-semibold text-brand-700">{so.trackingNumber}</span>
                  </p>
                )}
              </div>
              <div className="flex items-center gap-2">
                <StatusBadge status={so.status} />
                {so.trackingNumber && (
                  <Link to={`/track/${so.trackingNumber}`} className="btn-secondary py-1 text-xs">
                    <Truck className="h-3.5 w-3.5" /> Track
                  </Link>
                )}
              </div>
            </div>
            <div className="mt-3 divide-y divide-slate-100 text-sm">
              {so.items?.map((it) => (
                <div key={it.id} className="flex items-center justify-between py-2.5">
                  <div>
                    <Link to={`/products/${it.productId}`} className="font-semibold text-slate-900 hover:text-brand-700">{it.productNameSnapshot}</Link>
                    <p className="text-xs text-slate-500">{it.quantity} {prettyEnum(it.unitSnapshot)} × {formatCurrency(it.unitPriceSnapshot)}</p>
                  </div>
                  <span className="font-bold text-slate-900">{formatCurrency(it.lineTotal)}</span>
                </div>
              ))}
            </div>
            <div className="mt-2 flex justify-end gap-4 border-t border-slate-100 pt-2 text-xs text-slate-600">
              <span>Subtotal: <b>{formatCurrency(so.subtotalAmount)}</b></span>
              <span>Delivery: <b>{formatCurrency(so.deliveryCharge)}</b></span>
              <span className="text-brand-800">Total: <b>{formatCurrency(so.totalAmount)}</b></span>
            </div>
          </div>
        ))}
      </div>

      <div className="grid gap-6 md:grid-cols-2">
        <div className="card p-5">
          <h2 className="flex items-center gap-2 text-base font-bold text-slate-900"><MapPin className="h-4 w-4 text-brand-700" /> Shipping Address</h2>
          <p className="mt-2 text-sm font-semibold text-slate-800">{order.shippingRecipientName}</p>
          <p className="text-sm text-slate-600">{order.shippingAddressLine1}{order.shippingAddressLine2 ? `, ${order.shippingAddressLine2}` : ''}</p>
          <p className="text-sm text-slate-600">{order.shippingCityVillage}, {order.shippingDistrict}, {order.shippingState} - {order.shippingPincode}</p>
          <p className="mt-1 text-xs text-slate-500">Phone: {order.shippingPhone}</p>
        </div>

        <div className="card p-5">
          <h2 className="text-base font-bold text-slate-900">Invoice Summary</h2>
          <div className="mt-3 space-y-1.5 text-sm">
            <div className="flex justify-between text-slate-600"><span>Subtotal</span><span>{formatCurrency(order.subtotalAmount)}</span></div>
            <div className="flex justify-between text-slate-600"><span>Delivery Charge</span><span>{formatCurrency(order.deliveryCharge)}</span></div>
            <div className="flex justify-between border-t border-slate-100 pt-2 text-base font-extrabold text-brand-800">
              <span>Grand Total</span><span>{formatCurrency(order.totalAmount)}</span>
            </div>
            <div className="flex justify-between text-xs text-slate-500"><span>Payment Method</span><span>{prettyEnum(order.paymentMethod)}</span></div>
          </div>
        </div>
      </div>

      {payments.length > 0 && (
        <div className="card p-5">
          <h2 className="mb-3 text-base font-bold text-slate-900">Payment History</h2>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead><tr className="border-b border-slate-100 uppercase text-slate-500"><th className="py-2 pr-3">Reference</th><th className="py-2 pr-3">Method</th><th className="py-2 pr-3">Amount</th><th className="py-2 pr-3">Status</th><th className="py-2">Note</th></tr></thead>
              <tbody className="divide-y divide-slate-100">
                {payments.map((p) => (
                  <tr key={p.id}>
                    <td className="py-2.5 pr-3 font-mono font-semibold">{p.transactionReference}</td>
                    <td className="py-2.5 pr-3">{prettyEnum(p.paymentMethod)} {p.simulated && <span className="ml-1 rounded bg-amber-100 px-1.5 py-0.5 text-[10px] font-bold text-amber-800">DEMO</span>}</td>
                    <td className="py-2.5 pr-3 font-bold">{formatCurrency(p.amount)}</td>
                    <td className="py-2.5 pr-3"><StatusBadge status={p.status} /></td>
                    <td className="py-2.5 text-slate-500">{p.rawSummary}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <ConfirmModal
        open={cancelOpen}
        title="Cancel this order?"
        message="This will cancel eligible suborders and automatically restore the purchased stock."
        confirmLabel="Yes, Cancel Order"
        danger
        onConfirm={handleCancel}
        onCancel={() => setCancelOpen(false)}
      />
    </div>
  );
}
