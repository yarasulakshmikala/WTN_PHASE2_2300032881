import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Star, Trash2 } from 'lucide-react';
import { reviewApi } from '../../api/services';
import { extractError } from '../../api/client';
import { formatDate } from '../../utils/format';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner, EmptyState } from '../../components/UI';

export default function ReviewsPage() {
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const toast = useToast();

  const load = () => {
    setLoading(true);
    reviewApi.getMyReviews({ size: 20 }).then((r) => setReviews(r.data.data?.content || [])).finally(() => setLoading(false));
  };

  useEffect(load, []);

  const remove = async (id) => {
    try { await reviewApi.remove(id); toast.success('Review deleted.'); load(); }
    catch (err) { toast.error(extractError(err)); }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-extrabold text-slate-900">My Product Reviews</h1>
      {reviews.length === 0 ? (
        <EmptyState icon={Star} title="No reviews submitted yet" description="Once an order is delivered, visit the product page to share verified feedback." />
      ) : (
        <div className="space-y-3">
          {reviews.map((r) => (
            <div key={r.id} className="card p-5">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div>
                  <Link to={`/products/${r.productId}`} className="font-bold text-slate-900 hover:text-brand-700">{r.productName}</Link>
                  <p className="text-xs text-slate-500">{r.farmName} • {formatDate(r.createdAt)}</p>
                </div>
                <div className="flex items-center gap-3">
                  <span className="rounded-lg bg-amber-50 px-2 py-1 text-xs font-bold text-amber-700">{r.rating} ★</span>
                  <button onClick={() => remove(r.id)} className="text-red-500 hover:text-red-700"><Trash2 className="h-4 w-4" /></button>
                </div>
              </div>
              {r.title && <p className="mt-2 text-sm font-semibold text-slate-800">{r.title}</p>}
              <p className="mt-1 text-sm text-slate-600">{r.comment}</p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
