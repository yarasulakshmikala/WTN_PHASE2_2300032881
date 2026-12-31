import { useEffect, useState } from 'react';
import { Truck, ClipboardList } from 'lucide-react';
import { orderApi, deliveryApi } from '../../api/services';
import { extractError } from '../../api/client';
import { formatCurrency, formatDate, ORDER_STATUSES } from '../../utils/format';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner, StatusBadge, EmptyState, Pagination } from '../../components/UI';

export default function FarmerOrdersPage() {
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [dispatchOrder, setDispatchOrder] = useState(null);
  const [dispatchForm, setDispatchForm] = useState({ transportPartner: 'AgriExpress Logistics (Mock)', vehicleNumber: 'MH-15-TR-4402', driverName: '', driverPhone: '' });
  const toast = useToast();

  const load = (p = page) => {
    setLoading(true);
    orderApi.getFarmerOrders({ page: p, size: 15 })
      .then((r) => setData(r.data.data))
      .catch((e) => toast.error(extractError(e)))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(page); }, [page]);

  const changeStatus = async (sellerOrderId, status) => {
    try {
      await orderApi.updateSellerStatus(sellerOrderId, { status });
      toast.success(`Order status updated to ${status}.`);
      load(page);
    } catch (e) {
      toast.error(extractError(e));
    }
  };

  const assignDelivery = async (e) => {
    e.preventDefault();
    try {
      const res = await deliveryApi.assign(dispatchOrder.id, dispatchForm);
      toast.success(`Dispatched! Tracking #: ${res.data.data.trackingNumber}`);
      setDispatchOrder(null);
      load(page);
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-extrabold text-slate-900">Farmer Order Management</h1>
      {data.content.length === 0 ? (
        <EmptyState icon={ClipboardList} title="No incoming orders" description="When buyers purchase your produce, their suborders appear here." />
      ) : (
        <div className="space-y-4">
          {data.content.map((so) => (
            <div key={so.id} className="card p-5">
              <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-100 pb-3">
                <div>
                  <p className="font-mono text-sm font-extrabold text-slate-900">{so.sellerOrderNumber}</p>
                  <p className="text-xs text-slate-500">Buyer: {so.buyerName} • {so.shippingCityVillage}, {so.shippingState} • {formatDate(so.createdAt)}</p>
                </div>
                <div className="flex flex-wrap items-center gap-2">
                  <StatusBadge status={so.status} />
                  <span className="text-base font-extrabold text-brand-800">{formatCurrency(so.totalAmount)}</span>
                </div>
              </div>

              <div className="mt-3 text-sm text-slate-700">
                {so.items?.map((i) => (
                  <p key={i.id}>• {i.productNameSnapshot} — {i.quantity} {i.unitSnapshot} ({formatCurrency(i.lineTotal)})</p>
                ))}
              </div>

              <div className="mt-4 flex flex-wrap items-center justify-between gap-3 border-t border-slate-100 pt-3">
                <div className="text-xs text-slate-500">
                  {so.trackingNumber ? `Tracking: ${so.trackingNumber} (${so.transportPartner})` : 'No transport assigned yet'}
                </div>
                <div className="flex flex-wrap items-center gap-2">
                  {!['CANCELLED', 'DELIVERED'].includes(so.status) && (
                    <>
                      <select
                        className="input-field w-auto py-1.5 text-xs font-semibold"
                        value={so.status}
                        onChange={(e) => changeStatus(so.id, e.target.value)}
                      >
                        {ORDER_STATUSES.map((st) => <option key={st} value={st}>{st}</option>)}
                      </select>
                      <button onClick={() => setDispatchOrder(so)} className="btn-primary py-1.5 text-xs">
                        <Truck className="h-3.5 w-3.5" /> {so.trackingNumber ? 'Update Dispatch' : 'Assign Delivery'}
                      </button>
                    </>
                  )}
                </div>
              </div>
            </div>
          ))}
          <Pagination page={data.page} totalPages={data.totalPages} onChange={setPage} />
        </div>
      )}

      {dispatchOrder && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <form onSubmit={assignDelivery} className="w-full max-w-md space-y-4 rounded-2xl bg-white p-6 shadow-xl">
            <h3 className="text-lg font-bold text-slate-900">Assign Mock Logistics — {dispatchOrder.sellerOrderNumber}</h3>
            <div><label className="label-text">Transport Partner</label><input required className="input-field" value={dispatchForm.transportPartner} onChange={(e) => setDispatchForm({ ...dispatchForm, transportPartner: e.target.value })} /></div>
            <div><label className="label-text">Vehicle Number</label><input className="input-field" value={dispatchForm.vehicleNumber} onChange={(e) => setDispatchForm({ ...dispatchForm, vehicleNumber: e.target.value })} /></div>
            <div className="grid grid-cols-2 gap-3">
              <div><label className="label-text">Driver Name</label><input className="input-field" value={dispatchForm.driverName} onChange={(e) => setDispatchForm({ ...dispatchForm, driverName: e.target.value })} /></div>
              <div><label className="label-text">Driver Phone</label><input className="input-field" value={dispatchForm.driverPhone} onChange={(e) => setDispatchForm({ ...dispatchForm, driverPhone: e.target.value })} /></div>
            </div>
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setDispatchOrder(null)} className="btn-secondary">Cancel</button>
              <button type="submit" className="btn-primary">Confirm Dispatch</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
