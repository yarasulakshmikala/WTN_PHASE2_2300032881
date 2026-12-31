import { Link } from 'react-router-dom';
import { MapPin, Star, ShoppingCart, Heart, BadgeCheck } from 'lucide-react';
import { resolveAssetUrl, extractError } from '../api/client';
import { formatCurrency, prettyEnum } from '../utils/format';
import { cartApi, wishlistApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import { useAppData } from '../context/AppDataContext';
import { useToast } from '../context/ToastContext';

export default function ProductCard({ product }) {
  const { isBuyer, isAuthenticated } = useAuth();
  const { refreshCart } = useAppData();
  const toast = useToast();

  const handleAddToCart = async (e) => {
    e.preventDefault();
    if (!isAuthenticated) {
      toast.info('Please log in as a buyer to add items to your cart.');
      return;
    }
    if (!isBuyer) {
      toast.info('Switch to a buyer account to purchase produce.');
      return;
    }
    try {
      await cartApi.addItem(product.id, Number(product.minOrderQuantity) || 1);
      await refreshCart();
      toast.success(`Added ${product.name} to cart.`);
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const handleWishlist = async (e) => {
    e.preventDefault();
    if (!isBuyer) {
      toast.info('Log in as a buyer to save items to your wishlist.');
      return;
    }
    try {
      await wishlistApi.add(product.id);
      toast.success(`Saved ${product.name} to wishlist.`);
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  return (
    <Link
      to={`/products/${product.id}`}
      className="card group flex flex-col overflow-hidden transition hover:-translate-y-0.5 hover:border-brand-300 hover:shadow-md"
    >
      <div className="relative aspect-[4/3] overflow-hidden bg-slate-100">
        <img
          src={resolveAssetUrl(product.primaryImageUrl)}
          alt={product.name}
          className="h-full w-full object-cover transition duration-300 group-hover:scale-105"
        />
        <div className="absolute left-3 top-3 flex flex-wrap gap-1.5">
          <span className="rounded-full bg-white/95 px-2.5 py-0.5 text-[11px] font-semibold text-brand-800 shadow-sm">
            {product.categoryName}
          </span>
          {product.farmingMethod === 'ORGANIC' && (
            <span className="rounded-full bg-brand-700 px-2.5 py-0.5 text-[11px] font-semibold text-white shadow-sm">
              Organic
            </span>
          )}
        </div>
        <button
          onClick={handleWishlist}
          title="Add to Wishlist"
          className="absolute right-3 top-3 flex h-8 w-8 items-center justify-center rounded-full bg-white/90 text-slate-600 shadow-sm transition hover:bg-red-50 hover:text-red-600"
        >
          <Heart className="h-4 w-4" />
        </button>
      </div>

      <div className="flex flex-1 flex-col p-4">
        <div className="flex items-start justify-between gap-2">
          <h3 className="line-clamp-1 text-base font-bold text-slate-900 group-hover:text-brand-800">
            {product.name}
          </h3>
          {Number(product.totalReviews) > 0 && (
            <span className="inline-flex shrink-0 items-center gap-0.5 rounded-md bg-amber-50 px-1.5 py-0.5 text-xs font-bold text-amber-700">
              <Star className="h-3 w-3 fill-amber-400 text-amber-400" />
              {Number(product.avgRating).toFixed(1)}
            </span>
          )}
        </div>

        <p className="mt-1 flex items-center gap-1 text-xs font-medium text-slate-500">
          {product.farmerVerificationStatus === 'VERIFIED' && (
            <BadgeCheck className="h-3.5 w-3.5 text-brand-600" />
          )}
          <span className="truncate">{product.farmName}</span>
        </p>

        <p className="mt-1 flex items-center gap-1 text-xs text-slate-400">
          <MapPin className="h-3 w-3" />
          {product.district}, {product.state}
        </p>

        <div className="mt-auto flex items-end justify-between border-t border-slate-100 pt-3.5 mt-4">
          <div>
            <div className="flex items-baseline gap-1">
              <span className="text-lg font-extrabold text-brand-800">
                {formatCurrency(product.pricePerUnit)}
              </span>
              <span className="text-xs font-medium text-slate-500">/ {prettyEnum(product.unit)}</span>
            </div>
            <p className="text-[11px] text-slate-400">
              {product.available && Number(product.quantityAvailable) > 0
                ? `${product.quantityAvailable} ${prettyEnum(product.unit)} in stock`
                : 'Out of stock'}
            </p>
          </div>
          <button
            onClick={handleAddToCart}
            disabled={!product.available || Number(product.quantityAvailable) <= 0}
            className="flex h-9 w-9 items-center justify-center rounded-xl bg-brand-700 text-white shadow-sm transition hover:bg-brand-800 disabled:bg-slate-200 disabled:text-slate-400"
            title="Add to Cart"
          >
            <ShoppingCart className="h-4 w-4" />
          </button>
        </div>
      </div>
    </Link>
  );
}
