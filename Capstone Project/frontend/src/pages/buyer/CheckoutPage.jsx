import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { MapPin, CreditCard, Banknote, ShieldCheck } from 'lucide-react';
import { userApi, orderApi, paymentApi } from '../../api/services';
import { extractError } from '../../api/client';
import { formatCurrency } from '../../utils/format';
import { useAppData } from '../../context/AppDataContext';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner, ErrorBanner } from '../../components/UI';

export default function CheckoutPage() {
  const { cart, refreshCart } = useAppData();
  const [addresses, setAddresses] = useState([]);
  const [addressId, setAddressId] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('ONLINE_SIMULATED');
  const [simulateOutcome, setSimulateOutcome] = useState('SUCCESS');
  const [notes, setNotes] = useState('');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const toast = useToast();
  const navigate = useNavigate();

  useEffect(() => {
    Promise.all([refreshCart(), userApi.getAddresses()])
      .then(([, addrRes]) => {
        const list = addrRes.data.data || [];
        setAddresses(list);
        const def = list.find((a) => a.default) || list[0];
        if (def) setAddressId(def.id);
      })
      .finally(() => setLoading(false));
  }, [refreshCart]);

  const handleCheckout = async (e) => {
    e.preventDefault();
    if (!addressId) {
      setError('Please select or add a delivery address.');
      return;
    }
    setError('');
    setSubmitting(true);
    try {
      const orderRes = await orderApi.checkout({ addressId: Number(addressId), paymentMethod, notes });
      const order = orderRes.data.data;
      await refreshCart();

      if (paymentMethod === 'ONLINE_SIMULATED') {
        const payList = await paymentApi.getOrderPayments(order.id);
        const pendingPayment = payList.data.data?.[0];
        if (pendingPayment) {
          const vRes = await paymentApi.verify(pendingPayment.id, {
            simulateSuccess: simulateOutcome === 'SUCCESS',
            failureReason: simulateOutcome === 'SUCCESS' ? null : 'User chose simulated failure outcome.',
          });
          navigate('/payment/result', {
            state: { order, payment: vRes.data.data, success: simulateOutcome === 'SUCCESS' },
          });
          return;
        }
      }

      toast.success(`Order ${order.orderNumber} placed with Cash on Delivery!`);
      navigate('/payment/result', { state: { order, payment: null, success: true, cod: true } });
    } catch (err) {
      setError(extractError(err));
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <LoadingSpinner />;

  if (!cart?.items?.length) {
    return (
      <div className="card p-10 text-center">
        <p className="text-slate-600">Your cart is empty.</p>
        <Link to="/marketplace" className="btn-primary mt-4">Shop Produce</Link>
      </div>
    );
  }

  return (
    <form onSubmit={handleCheckout} className="space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-slate-900">Checkout</h1>
        <p className="text-sm text-slate-500">Multi-farmer carts automatically split into separate seller-wise suborders.</p>
      </div>
      <ErrorBanner message={error} />

      <div className="grid gap-6 lg:grid-cols-3">
        <div className="space-y-6 lg:col-span-2">
          {/* Addresses */}
          <div className="card p-6">
            <div className="mb-4 flex items-center justify-between">
              <h2 className="flex items-center gap-2 text-lg font-bold text-slate-900">
                <MapPin className="h-5 w-5 text-brand-700" /> Delivery Address
              </h2>
              <Link to="/addresses" className="text-xs font-bold text-brand-700 hover:underline">+ Manage Addresses</Link>
            </div>
            {addresses.length === 0 ? (
              <div className="rounded-xl bg-amber-50 p-4 text-sm text-amber-800">
                No saved addresses yet. <Link to="/addresses" className="font-bold underline">Add a delivery address</Link> to place your order.
              </div>
            ) : (
              <div className="grid gap-3 sm:grid-cols-2">
                {addresses.map((a) => (
                  <label
                    key={a.id}
                    className={`cursor-pointer rounded-xl border-2 p-4 transition ${
                      Number(addressId) === a.id ? 'border-brand-700 bg-brand-50/50' : 'border-slate-200 hover:border-slate-300'
                    }`}
                  >
                    <input type="radio" name="address" className="sr-only" checked={Number(addressId) === a.id} onChange={() => setAddressId(a.id)} />
                    <p className="text-sm font-bold text-slate-900">{a.label} — {a.recipientName}</p>
                    <p className="mt-1 text-xs text-slate-600">{a.addressLine1}{a.addressLine2 ? `, ${a.addressLine2}` : ''}</p>
                    <p className="text-xs text-slate-600">{a.villageOrCity}, {a.district}, {a.state} - {a.pincode}</p>
                    <p className="mt-1 text-xs text-slate-500">Phone: {a.phone}</p>
                  </label>
                ))}
              </div>
            )}
          </div>

          {/* Payment Method */}
          <div className="card p-6">
            <h2 className="mb-4 text-lg font-bold text-slate-900">Payment Method</h2>
            <div className="grid gap-3 sm:grid-cols-2">
              <label className={`cursor-pointer rounded-xl border-2 p-4 ${paymentMethod === 'ONLINE_SIMULATED' ? 'border-brand-700 bg-brand-50/50' : 'border-slate-200'}`}>
                <input type="radio" name="pm" className="sr-only" checked={paymentMethod === 'ONLINE_SIMULATED'} onChange={() => setPaymentMethod('ONLINE_SIMULATED')} />
                <div className="flex items-center gap-2 font-bold text-slate-900"><CreditCard className="h-5 w-5 text-brand-700" /> Online Payment (Simulated)</div>
                <p className="mt-1 text-xs text-slate-500">Demo workflow — no card details stored, no real money processed.</p>
              </label>
              <label className={`cursor-pointer rounded-xl border-2 p-4 ${paymentMethod === 'COD' ? 'border-brand-700 bg-brand-50/50' : 'border-slate-200'}`}>
                <input type="radio" name="pm" className="sr-only" checked={paymentMethod === 'COD'} onChange={() => setPaymentMethod('COD')} />
                <div className="flex items-center gap-2 font-bold text-slate-900"><Banknote className="h-5 w-5 text-brand-700" /> Cash on Delivery</div>
                <p className="mt-1 text-xs text-slate-500">Pay upon delivery directly at your doorstep.</p>
              </label>
            </div>

            {paymentMethod === 'ONLINE_SIMULATED' && (
              <div className="mt-4 rounded-xl border border-amber-200 bg-amber-50 p-4 text-xs text-amber-900">
                <p className="font-bold">Demo Payment Simulator (No Real Transaction)</p>
                <div className="mt-2 flex gap-4">
                  <label className="inline-flex items-center gap-1.5 font-semibold">
                    <input type="radio" checked={simulateOutcome === 'SUCCESS'} onChange={() => setSimulateOutcome('SUCCESS')} /> Simulate Success
                  </label>
                  <label className="inline-flex items-center gap-1.5 font-semibold">
                    <input type="radio" checked={simulateOutcome === 'FAILURE'} onChange={() => setSimulateOutcome('FAILURE')} /> Simulate Failure
                  </label>
                </div>
              </div>
            )}

            <div className="mt-4">
              <label className="label-text">Delivery Notes (Optional)</label>
              <textarea rows={2} className="input-field" value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="Any packing or delivery instructions..." />
            </div>
          </div>
        </div>

        {/* Summary */}
        <div className="card h-fit p-6">
          <h2 className="text-lg font-bold text-slate-900">Order Total</h2>
          <div className="mt-4 space-y-2 border-b border-slate-100 pb-4 text-sm">
            {cart.items.map((it) => (
              <div key={it.id} className="flex justify-between gap-2 text-slate-600">
                <span className="truncate">{it.productName} × {it.quantity}</span>
                <span className="font-semibold text-slate-900">{formatCurrency(it.lineTotal)}</span>
              </div>
            ))}
          </div>
          <div className="mt-4 space-y-2 text-sm">
            <div className="flex justify-between text-slate-600"><span>Subtotal</span><span>{formatCurrency(cart.subtotal)}</span></div>
            <div className="flex justify-between text-slate-600"><span>Delivery ({cart.sellerCount} farms)</span><span>{formatCurrency(cart.estimatedDeliveryCharge)}</span></div>
            <div className="flex justify-between border-t border-slate-100 pt-3 text-base font-extrabold text-brand-800">
              <span>Payable Total</span><span>{formatCurrency(cart.estimatedTotal)}</span>
            </div>
          </div>
          <button type="submit" disabled={submitting || !addressId} className="btn-primary mt-5 w-full py-3">
            {submitting ? 'Placing Order...' : 'Place Order'}
          </button>
          <p className="mt-3 flex items-center justify-center gap-1 text-[11px] text-slate-400">
            <ShieldCheck className="h-3.5 w-3.5" /> Server-verified stock & totals
          </p>
        </div>
      </div>
    </form>
  );
}
