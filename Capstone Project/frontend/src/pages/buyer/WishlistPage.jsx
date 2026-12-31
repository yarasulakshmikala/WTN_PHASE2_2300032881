import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Heart, Trash2 } from 'lucide-react';
import { wishlistApi } from '../../api/services';
import { extractError } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import ProductCard from '../../components/ProductCard';
import { LoadingSpinner, EmptyState } from '../../components/UI';

export default function WishlistPage() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const toast = useToast();

  const load = () => {
    setLoading(true);
    wishlistApi.get()
      .then((r) => setItems(r.data.data || []))
      .catch((e) => toast.error(extractError(e)))
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const remove = async (productId) => {
    try {
      const r = await wishlistApi.remove(productId);
      setItems(r.data.data || []);
      toast.success('Removed from wishlist.');
    } catch (e) {
      toast.error(extractError(e));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-extrabold text-slate-900">My Wishlist</h1>
      {items.length === 0 ? (
        <EmptyState
          icon={Heart}
          title="No saved produce yet"
          description="Tap the heart icon on any product listing to bookmark it for later."
          action={<Link to="/marketplace" className="btn-primary">Explore Produce</Link>}
        />
      ) : (
        <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
          {items.map((p) => (
            <div key={p.id} className="relative">
              <ProductCard product={p} />
              <button
                onClick={() => remove(p.id)}
                className="mt-2 inline-flex w-full items-center justify-center gap-1 rounded-xl border border-red-200 bg-white py-1.5 text-xs font-semibold text-red-600 hover:bg-red-50"
              >
                <Trash2 className="h-3.5 w-3.5" /> Remove from Wishlist
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
