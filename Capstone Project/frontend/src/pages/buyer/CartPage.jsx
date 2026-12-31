import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Trash2, ShoppingBag, ArrowRight } from 'lucide-react';
import { cartApi } from '../../api/services';
import { resolveAssetUrl, extractError } from '../../api/client';
import { formatCurrency, prettyEnum } from '../../utils/format';
import { useAppData } from '../../context/AppDataContext';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner, EmptyState } from '../../components/UI';

export default function CartPage() {
  const { cart, setCart, refreshCart } = useAppData();
  const [loading, setLoading] = useState(true);
  const toast = useToast();

  useEffect(() => {
    refreshCart().finally(() => setLoading(false));
  }, [refreshCart]);

  const updateQty = async (itemId, qty) => {
    try {
      const res = await cartApi.updateItem(itemId, Number(qty));
      setCart(res.data.data);
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const removeItem = async (itemId) => {
    try {
      const res = await cartApi.removeItem(itemId);
      setCart(res.data.data);
      toast.success('Item removed from cart.');
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  if (!cart?.items?.length) {
    return (
      <EmptyState
        icon={ShoppingBag}
        title="Your shopping cart is empty"
        description="Explore fresh vegetables, fruits, grains, and spices direct from verified farmers."
        action={<Link to="/marketplace" className="btn-primary">Browse Marketplace</Link>}
      />
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-slate-900">Shopping Cart</h1>
        <p className="text-sm text-slate-500">
          {cart.totalItemCount} item(s) across {cart.sellerCount} farm(s). Totals & delivery charges are calculated by the server.
        </p>
      </div>

      <div className="grid gap-6 lg:grid-cols-3">
        <div className="space-y-3 lg:col-span-2">
          {cart.items.map((item) => (
            <div key={item.id} className="card flex flex-wrap items-center gap-4 p-4">
              <img src={resolveAssetUrl(item.primaryImageUrl)} alt={item.productName} className="h-20 w-20 rounded-xl object-cover" />
              <div className="min-w-0 flex-1">
                <Link to={`/products/${item.productId}`} className="font-bold text-slate-900 hover:text-brand-700">{item.productName}</Link>
                <p className="text-xs text-slate-500">{item.farmName}</p>
                <p className="mt-1 text-sm font-bold text-brand-800">
                  {formatCurrency(item.unitPrice)} / {prettyEnum(item.unit)}
                </p>
                {!item.available && <p className="text-xs font-semibold text-red-600">Stock changed — please adjust quantity.</p>}
              </div>
              <div className="flex items-center gap-2">
                <input
                  type="number"
                  step="0.5"
                  min={item.minOrderQuantity}
                  max={item.availableStock}
                  defaultValue={item.quantity}
                  onBlur={(e) => {
                    if (Number(e.target.value) !== Number(item.quantity)) updateQty(item.id, e.target.value);
                  }}
                  className="input-field w-20 py-1.5 text-center font-bold"
                />
                <span className="text-xs text-slate-500">{prettyEnum(item.unit)}</span>
              </div>
              <div className="text-right">
                <p className="font-extrabold text-slate-900">{formatCurrency(item.lineTotal)}</p>
                <button onClick={() => removeItem(item.id)} className="mt-1 inline-flex items-center gap-1 text-xs text-red-600 hover:underline">
                  <Trash2 className="h-3.5 w-3.5" /> Remove
                </button>
              </div>
            </div>
          ))}
        </div>

        <div className="card h-fit p-6">
          <h2 className="text-lg font-bold text-slate-900">Order Summary</h2>
          <div className="mt-4 space-y-2.5 text-sm">
            <div className="flex justify-between text-slate-600">
              <span>Subtotal</span>
              <span className="font-semibold text-slate-900">{formatCurrency(cart.subtotal)}</span>
            </div>
            <div className="flex justify-between text-slate-600">
              <span>Est. Delivery ({cart.sellerCount} farm{cart.sellerCount > 1 ? 's' : ''})</span>
              <span className="font-semibold text-slate-900">{formatCurrency(cart.estimatedDeliveryCharge)}</span>
            </div>
            <p className="text-[11px] text-slate-400">Free delivery per farm on orders ₹1,000 or more.</p>
            <div className="flex justify-between border-t border-slate-100 pt-3 text-base font-extrabold text-slate-900">
              <span>Estimated Total</span>
              <span className="text-brand-800">{formatCurrency(cart.estimatedTotal)}</span>
            </div>
          </div>
          <Link to="/checkout" className="btn-primary mt-5 w-full py-3">
            Proceed to Checkout <ArrowRight className="h-4 w-4" />
          </Link>
        </div>
      </div>
    </div>
  );
}
