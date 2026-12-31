import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import {
  MapPin, BadgeCheck, Star, ShoppingCart, Heart, Calendar, ShieldAlert, Sprout,
} from 'lucide-react';
import { productApi, cartApi, wishlistApi, reviewApi, reportApi } from '../../api/services';
import { resolveAssetUrl, extractError } from '../../api/client';
import { formatCurrency, formatDate, prettyEnum } from '../../utils/format';
import { useAuth } from '../../context/AuthContext';
import { useAppData } from '../../context/AppDataContext';
import { useToast } from '../../context/ToastContext';
import ProductCard from '../../components/ProductCard';
import { LoadingSpinner, ErrorBanner } from '../../components/UI';

export default function ProductDetailsPage() {
  const { id } = useParams();
  const [product, setProduct] = useState(null);
  const [related, setRelated] = useState([]);
  const [reviews, setReviews] = useState([]);
  const [selectedImg, setSelectedImg] = useState(0);
  const [qty, setQty] = useState(1);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [reviewForm, setReviewForm] = useState({ rating: 5, title: '', comment: '' });
  const [reportOpen, setReportOpen] = useState(false);
  const [reportReason, setReportReason] = useState('Misleading price or quality');

  const { isBuyer, isAuthenticated } = useAuth();
  const { refreshCart } = useAppData();
  const toast = useToast();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const [pRes, rRes, revRes] = await Promise.all([
        productApi.getById(id),
        productApi.getRelated(id, 4),
        reviewApi.getProductReviews(id, { size: 10 }),
      ]);
      const p = pRes.data.data;
      setProduct(p);
      setQty(Number(p.minOrderQuantity) || 1);
      setSelectedImg(0);
      setRelated(rRes.data.data || []);
      setReviews(revRes.data.data?.content || []);
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [id]);

  const handleAddToCart = async () => {
    if (!isBuyer) return toast.info('Please log in as a buyer to purchase.');
    try {
      await cartApi.addItem(product.id, Number(qty));
      await refreshCart();
      toast.success(`Added ${qty} ${prettyEnum(product.unit)} to cart.`);
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const handleWishlist = async () => {
    if (!isBuyer) return toast.info('Log in as a buyer to save items.');
    try {
      await wishlistApi.add(product.id);
      toast.success('Added to wishlist.');
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const submitReview = async (e) => {
    e.preventDefault();
    try {
      await reviewApi.create({ productId: product.id, ...reviewForm });
      toast.success('Review submitted! Thank you.');
      setReviewForm({ rating: 5, title: '', comment: '' });
      load();
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const submitReport = async (e) => {
    e.preventDefault();
    try {
      await reportApi.create(product.id, { reason: reportReason, description: 'Flagged by user from product page.' });
      toast.success('Report submitted for admin review.');
      setReportOpen(false);
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  if (loading) return <LoadingSpinner />;
  if (error || !product) return <div className="mx-auto max-w-4xl px-4 py-10"><ErrorBanner message={error || 'Product not found.'} onRetry={load} /></div>;

  const images = product.images?.length ? product.images : [{ imageUrl: product.primaryImageUrl, altText: product.name }];

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="mb-4 text-xs font-medium text-slate-500">
        <Link to="/marketplace" className="hover:text-brand-700">Marketplace</Link> / {product.categoryName} / <span className="text-slate-800">{product.name}</span>
      </div>

      <div className="grid gap-8 lg:grid-cols-2">
        {/* Image Gallery */}
        <div className="space-y-3">
          <div className="card overflow-hidden">
            <img
              src={resolveAssetUrl(images[selectedImg]?.imageUrl)}
              alt={images[selectedImg]?.altText || product.name}
              className="aspect-[4/3] w-full object-cover"
            />
          </div>
          {images.length > 1 && (
            <div className="flex gap-2 overflow-x-auto pb-1">
              {images.map((img, i) => (
                <button
                  key={img.id || i}
                  onClick={() => setSelectedImg(i)}
                  className={`h-16 w-20 shrink-0 overflow-hidden rounded-xl border-2 ${selectedImg === i ? 'border-brand-700' : 'border-transparent'}`}
                >
                  <img src={resolveAssetUrl(img.imageUrl)} alt="" className="h-full w-full object-cover" />
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Product Info */}
        <div className="card flex flex-col p-6 sm:p-8">
          <div className="flex flex-wrap items-center gap-2">
            <span className="rounded-full bg-brand-50 px-3 py-1 text-xs font-bold text-brand-800">{product.categoryName}</span>
            <span className="rounded-full bg-harvest-50 px-3 py-1 text-xs font-bold text-harvest-700">{prettyEnum(product.farmingMethod)}</span>
            <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-semibold text-slate-700">Grade: {prettyEnum(product.qualityGrade)}</span>
          </div>

          <h1 className="mt-3 text-3xl font-extrabold text-slate-900">{product.name}</h1>
          {product.cropVariety && <p className="text-sm font-medium text-slate-500">Variety: {product.cropVariety}</p>}

          <div className="mt-4 flex items-center gap-3">
            <div className="flex items-baseline gap-1">
              <span className="text-3xl font-extrabold text-brand-800">{formatCurrency(product.pricePerUnit)}</span>
              <span className="text-sm font-semibold text-slate-500">/ {prettyEnum(product.unit)}</span>
            </div>
            <span className="inline-flex items-center gap-1 rounded-lg bg-amber-50 px-2 py-1 text-xs font-bold text-amber-700">
              <Star className="h-3.5 w-3.5 fill-amber-400 text-amber-400" />
              {Number(product.avgRating || 0).toFixed(1)} ({product.totalReviews} reviews)
            </span>
          </div>

          <p className="mt-4 text-sm leading-relaxed text-slate-600">{product.description}</p>

          <div className="mt-5 grid grid-cols-2 gap-3 rounded-xl bg-slate-50 p-4 text-sm">
            <div>
              <p className="text-xs text-slate-400">Available Stock</p>
              <p className="font-bold text-slate-900">{product.quantityAvailable} {prettyEnum(product.unit)}</p>
            </div>
            <div>
              <p className="text-xs text-slate-400">Min Order Qty</p>
              <p className="font-bold text-slate-900">{product.minOrderQuantity} {prettyEnum(product.unit)}</p>
            </div>
            <div className="flex items-center gap-1.5">
              <Calendar className="h-4 w-4 text-brand-700" />
              <div>
                <p className="text-xs text-slate-400">Harvested</p>
                <p className="font-semibold text-slate-800">{formatDate(product.harvestDate)}</p>
              </div>
            </div>
            <div className="flex items-center gap-1.5">
              <MapPin className="h-4 w-4 text-brand-700" />
              <div>
                <p className="text-xs text-slate-400">Origin</p>
                <p className="font-semibold text-slate-800">{product.district}, {product.state}</p>
              </div>
            </div>
          </div>

          <div className="mt-5 flex flex-wrap items-center gap-3">
            <div className="w-28">
              <label className="mb-1 block text-[11px] font-bold uppercase text-slate-500">Quantity</label>
              <input
                type="number"
                step="0.5"
                min={product.minOrderQuantity}
                max={product.quantityAvailable}
                value={qty}
                onChange={(e) => setQty(e.target.value)}
                className="input-field py-2 text-center font-bold"
              />
            </div>
            <button
              onClick={handleAddToCart}
              disabled={!product.available || Number(product.quantityAvailable) <= 0}
              className="btn-primary mt-5 flex-1 py-3"
            >
              <ShoppingCart className="h-4 w-4" />
              {product.available && Number(product.quantityAvailable) > 0 ? 'Add to Cart' : 'Out of Stock'}
            </button>
            <button onClick={handleWishlist} className="btn-secondary mt-5 p-3" title="Add to Wishlist">
              <Heart className="h-5 w-5" />
            </button>
          </div>

          {/* Farmer Box */}
          <div className="mt-6 flex items-center justify-between rounded-xl border border-brand-100 bg-brand-50/50 p-4">
            <div className="flex items-center gap-3">
              <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-brand-700 text-white">
                <Sprout className="h-5 w-5" />
              </div>
              <div>
                <p className="flex items-center gap-1 text-sm font-bold text-slate-900">
                  {product.farmName}
                  {product.farmerVerificationStatus === 'VERIFIED' && <BadgeCheck className="h-4 w-4 text-brand-600" />}
                </p>
                <p className="text-xs text-slate-500">Grown by {product.farmerName}</p>
              </div>
            </div>
            <Link to={`/farmers/${product.farmerId}`} className="btn-secondary py-1.5 text-xs">View Farm</Link>
          </div>

          {isAuthenticated && (
            <button onClick={() => setReportOpen(!reportOpen)} className="mt-4 inline-flex items-center gap-1 self-start text-xs font-medium text-slate-400 hover:text-red-600">
              <ShieldAlert className="h-3.5 w-3.5" /> Report this listing
            </button>
          )}
          {reportOpen && (
            <form onSubmit={submitReport} className="mt-3 flex gap-2">
              <input value={reportReason} onChange={(e) => setReportReason(e.target.value)} className="input-field py-1.5 text-xs" />
              <button className="btn-danger py-1.5 text-xs">Submit</button>
            </form>
          )}
        </div>
      </div>

      {/* Reviews */}
      <section className="mt-12 grid gap-8 lg:grid-cols-3">
        <div className="card p-6">
          <h2 className="text-lg font-bold text-slate-900">Write a Review</h2>
          <p className="mt-1 text-xs text-slate-500">Only buyers with a delivered order for this product can submit a verified review.</p>
          {isBuyer ? (
            <form onSubmit={submitReview} className="mt-4 space-y-3">
              <div>
                <label className="label-text">Rating (1–5)</label>
                <select className="input-field" value={reviewForm.rating} onChange={(e) => setReviewForm((p) => ({ ...p, rating: Number(e.target.value) }))}>
                  {[5, 4, 3, 2, 1].map((n) => <option key={n} value={n}>{n} Star{n > 1 ? 's' : ''}</option>)}
                </select>
              </div>
              <div>
                <label className="label-text">Title</label>
                <input className="input-field" value={reviewForm.title} onChange={(e) => setReviewForm((p) => ({ ...p, title: e.target.value }))} />
              </div>
              <div>
                <label className="label-text">Comment</label>
                <textarea required minLength={5} rows={3} className="input-field" value={reviewForm.comment} onChange={(e) => setReviewForm((p) => ({ ...p, comment: e.target.value }))} />
              </div>
              <button className="btn-primary w-full">Submit Review</button>
            </form>
          ) : (
            <p className="mt-4 text-sm text-slate-500">
              <Link to="/login" className="font-bold text-brand-700 hover:underline">Log in as a buyer</Link> to leave feedback.
            </p>
          )}
        </div>

        <div className="space-y-3 lg:col-span-2">
          <h2 className="text-lg font-bold text-slate-900">Customer Reviews ({reviews.length})</h2>
          {reviews.length === 0 ? (
            <div className="card p-8 text-center text-sm text-slate-500">No reviews yet. Be the first verified buyer to review!</div>
          ) : (
            reviews.map((r) => (
              <div key={r.id} className="card p-5">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm font-bold text-slate-900">{r.buyerName} <span className="ml-2 rounded-full bg-emerald-50 px-2 py-0.5 text-[10px] font-bold text-emerald-700">Verified Purchase</span></p>
                    <p className="text-xs text-slate-400">{formatDate(r.createdAt)}</p>
                  </div>
                  <span className="inline-flex items-center gap-1 rounded-lg bg-amber-50 px-2 py-1 text-xs font-bold text-amber-700">
                    <Star className="h-3.5 w-3.5 fill-amber-400 text-amber-400" /> {r.rating}/5
                  </span>
                </div>
                {r.title && <p className="mt-2 text-sm font-semibold text-slate-800">{r.title}</p>}
                <p className="mt-1 text-sm text-slate-600">{r.comment}</p>
              </div>
            ))
          )}
        </div>
      </section>

      {/* Related */}
      {related.length > 0 && (
        <section className="mt-12">
          <h2 className="mb-5 text-2xl font-extrabold text-slate-900">Related Produce</h2>
          <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
            {related.map((rp) => <ProductCard key={rp.id} product={rp} />)}
          </div>
        </section>
      )}
    </div>
  );
}
