import { Link, useLocation } from 'react-router-dom';
import { CheckCircle2, XCircle } from 'lucide-react';
import { formatCurrency } from '../../utils/format';

export default function PaymentResultPage() {
  const { state } = useLocation();
  const order = state?.order;
  const payment = state?.payment;
  const success = state?.success !== false;
  const cod = state?.cod;

  return (
    <div className="mx-auto max-w-lg px-4 py-12">
      <div className="card p-8 text-center">
        {success ? (
          <CheckCircle2 className="mx-auto h-14 w-14 text-emerald-600" />
        ) : (
          <XCircle className="mx-auto h-14 w-14 text-red-600" />
        )}
        <h1 className="mt-4 text-2xl font-extrabold text-slate-900">
          {cod ? 'Order Placed (Cash on Delivery)' : success ? 'Simulated Payment Successful' : 'Simulated Payment Failed'}
        </h1>
        <p className="mt-2 text-sm text-slate-500">
          {cod
            ? 'Your order has been routed to the farmer(s). Please pay on delivery.'
            : success
            ? 'Demo mode: no real money was processed. Your order is now confirmed!'
            : 'The simulated payment failed. You can retry payment from your order details page.'}
        </p>

        {order && (
          <div className="mt-6 space-y-2 rounded-xl bg-slate-50 p-4 text-left text-sm">
            <div className="flex justify-between"><span className="text-slate-500">Order #</span><span className="font-bold">{order.orderNumber}</span></div>
            <div className="flex justify-between"><span className="text-slate-500">Total Amount</span><span className="font-bold text-brand-800">{formatCurrency(order.totalAmount)}</span></div>
            <div className="flex justify-between"><span className="text-slate-500">Suborders (Farms)</span><span className="font-bold">{order.sellerOrders?.length || 1}</span></div>
            {payment && (
              <div className="flex justify-between"><span className="text-slate-500">Reference</span><span className="font-mono text-xs font-semibold">{payment.transactionReference}</span></div>
            )}
          </div>
        )}

        <div className="mt-6 flex flex-wrap justify-center gap-3">
          {order && <Link to={`/orders/${order.id}`} className="btn-primary">View Order Details</Link>}
          <Link to="/orders" className="btn-secondary">All My Orders</Link>
        </div>
      </div>
    </div>
  );
}
