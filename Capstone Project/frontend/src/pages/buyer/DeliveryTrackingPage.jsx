import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { Truck, Search, MapPin } from 'lucide-react';
import { deliveryApi } from '../../api/services';
import { extractError } from '../../api/client';
import { formatDate, formatDateTime } from '../../utils/format';
import { StatusBadge, ErrorBanner, LoadingSpinner } from '../../components/UI';

export default function DeliveryTrackingPage() {
  const { trackingNumber: urlTrack } = useParams();
  const [query, setQuery] = useState(urlTrack || '');
  const [delivery, setDelivery] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const fetchTrack = async (code) => {
    if (!code.trim()) return;
    setLoading(true);
    setError('');
    setDelivery(null);
    try {
      const res = await deliveryApi.track(code.trim());
      setDelivery(res.data.data);
    } catch (err) {
      setError(extractError(err, 'No shipment found with that tracking number.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (urlTrack) fetchTrack(urlTrack);
  }, [urlTrack]);

  return (
    <div className="mx-auto max-w-3xl px-4 py-10">
      <div className="text-center">
        <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-brand-100 text-brand-700">
          <Truck className="h-6 w-6" />
        </div>
        <h1 className="mt-4 text-3xl font-extrabold text-slate-900">Track Your Shipment</h1>
        <p className="mt-1 text-sm text-slate-500">Enter your tracking number (e.g., TRK-YYYYMMDD-XXXXXX). Uses mock logistics data.</p>
      </div>

      <form onSubmit={(e) => { e.preventDefault(); fetchTrack(query); }} className="mt-6 flex gap-2">
        <div className="relative flex-1">
          <Search className="absolute left-3.5 top-3 h-4 w-4 text-slate-400" />
          <input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Enter tracking number..." className="input-field pl-10 font-mono" />
        </div>
        <button className="btn-primary px-6">Track</button>
      </form>

      <div className="mt-6">
        <ErrorBanner message={error} />
        {loading && <LoadingSpinner label="Locating shipment..." />}
        {delivery && (
          <div className="card space-y-6 p-6">
            <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-100 pb-4">
              <div>
                <p className="font-mono text-lg font-extrabold text-brand-800">{delivery.trackingNumber}</p>
                <p className="text-xs text-slate-500">Order {delivery.sellerOrderNumber} • {delivery.farmName}</p>
              </div>
              <StatusBadge status={delivery.status} />
            </div>

            <div className="grid gap-3 rounded-xl bg-slate-50 p-4 text-sm sm:grid-cols-3">
              <div><p className="text-xs text-slate-400">Transport Partner</p><p className="font-bold">{delivery.transportPartner || '—'}</p></div>
              <div><p className="text-xs text-slate-400">Current Location</p><p className="font-bold">{delivery.currentLocation || '—'}</p></div>
              <div><p className="text-xs text-slate-400">Estimated Delivery</p><p className="font-bold">{formatDate(delivery.estimatedDeliveryDate)}</p></div>
            </div>

            <div>
              <h2 className="mb-4 text-sm font-bold uppercase tracking-wide text-slate-600">Shipment Timeline</h2>
              <div className="space-y-4 border-l-2 border-brand-200 pl-5">
                {delivery.events?.map((ev) => (
                  <div key={ev.id} className="relative">
                    <span className="absolute -left-[27px] top-1 h-3 w-3 rounded-full border-2 border-white bg-brand-700" />
                    <p className="text-sm font-bold text-slate-900">{ev.status.replace(/_/g, ' ')}</p>
                    <p className="flex items-center gap-1 text-xs text-slate-500"><MapPin className="h-3 w-3" /> {ev.location} • {formatDateTime(ev.eventTime)}</p>
                    <p className="mt-0.5 text-sm text-slate-600">{ev.description}</p>
                  </div>
                ))}
              </div>
            </div>
            {delivery.mockLogistics && (
              <p className="rounded-lg bg-amber-50 px-3 py-2 text-xs text-amber-800">
                Note: This shipment uses mock transport tracking data for demonstration.
              </p>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
