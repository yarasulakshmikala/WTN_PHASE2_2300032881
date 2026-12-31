import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { BadgeCheck, MapPin, Phone, Mail, Star, Sprout } from 'lucide-react';
import { farmerApi, productApi, reviewApi } from '../../api/services';
import { extractError, resolveAssetUrl } from '../../api/client';
import ProductCard from '../../components/ProductCard';
import { LoadingSpinner, ErrorBanner, StatusBadge } from '../../components/UI';

export default function FarmerProfilePage() {
  const { id } = useParams();
  const [farmer, setFarmer] = useState(null);
  const [products, setProducts] = useState([]);
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    setLoading(true);
    Promise.all([
      farmerApi.getPublic(id),
      productApi.search({ farmerId: id, size: 20 }),
      reviewApi.getFarmerReviews(id, { size: 10 }),
    ])
      .then(([f, p, r]) => {
        setFarmer(f.data.data);
        setProducts(p.data.data?.content || []);
        setReviews(r.data.data?.content || []);
      })
      .catch((err) => setError(extractError(err)))
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) return <LoadingSpinner />;
  if (error || !farmer) return <div className="mx-auto max-w-4xl px-4 py-10"><ErrorBanner message={error || 'Farmer not found.'} /></div>;

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="card flex flex-col gap-6 p-6 sm:flex-row sm:items-center sm:p-8">
        <div className="flex h-24 w-24 shrink-0 items-center justify-center overflow-hidden rounded-2xl bg-brand-100 text-brand-700">
          {farmer.profilePhotoUrl ? (
            <img src={resolveAssetUrl(farmer.profilePhotoUrl)} alt={farmer.farmName} className="h-full w-full object-cover" />
          ) : (
            <Sprout className="h-10 w-10" />
          )}
        </div>
        <div className="flex-1">
          <div className="flex flex-wrap items-center gap-2">
            <h1 className="text-2xl font-extrabold text-slate-900">{farmer.farmName}</h1>
            <StatusBadge status={farmer.verificationStatus} />
            {farmer.verificationStatus === 'VERIFIED' && <BadgeCheck className="h-5 w-5 text-brand-600" />}
          </div>
          <p className="mt-1 text-sm font-medium text-slate-600">Farmer: {farmer.farmerName}</p>
          <p className="mt-2 max-w-2xl text-sm text-slate-500">{farmer.description || 'Direct farm-to-buyer agricultural producer.'}</p>
          <div className="mt-3 flex flex-wrap gap-4 text-xs font-medium text-slate-600">
            <span className="inline-flex items-center gap-1"><MapPin className="h-3.5 w-3.5 text-brand-700" /> {farmer.village}, {farmer.district}, {farmer.state}</span>
            <span className="inline-flex items-center gap-1"><Phone className="h-3.5 w-3.5 text-brand-700" /> {farmer.contactPhone}</span>
            {farmer.contactEmail && <span className="inline-flex items-center gap-1"><Mail className="h-3.5 w-3.5 text-brand-700" /> {farmer.contactEmail}</span>}
            <span className="inline-flex items-center gap-1 text-amber-700"><Star className="h-3.5 w-3.5 fill-amber-400 text-amber-400" /> {Number(farmer.avgRating || 0).toFixed(1)} ({farmer.totalReviews} reviews)</span>
          </div>
        </div>
      </div>

      <h2 className="mt-10 mb-4 text-2xl font-extrabold text-slate-900">Listings from {farmer.farmName} ({products.length})</h2>
      <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
        {products.map((p) => <ProductCard key={p.id} product={p} />)}
      </div>

      {reviews.length > 0 && (
        <div className="mt-10 space-y-3">
          <h2 className="text-xl font-extrabold text-slate-900">Farmer Reviews</h2>
          {reviews.map((r) => (
            <div key={r.id} className="card p-4">
              <div className="flex items-center justify-between text-sm">
                <span className="font-bold text-slate-900">{r.buyerName} on {r.productName}</span>
                <span className="font-bold text-amber-700">{r.rating} ★</span>
              </div>
              <p className="mt-1 text-sm text-slate-600">{r.comment}</p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
