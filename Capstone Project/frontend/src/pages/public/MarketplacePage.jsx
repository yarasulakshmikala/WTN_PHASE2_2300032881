import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Search, SlidersHorizontal, RotateCcw } from 'lucide-react';
import { categoryApi, productApi } from '../../api/services';
import { extractError } from '../../api/client';
import { FARMING_METHODS, INDIAN_STATES, prettyEnum } from '../../utils/format';
import ProductCard from '../../components/ProductCard';
import { LoadingSpinner, ErrorBanner, EmptyState, Pagination } from '../../components/UI';

export default function MarketplacePage() {
  const [params, setParams] = useSearchParams();
  const [categories, setCategories] = useState([]);
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [filters, setFilters] = useState({
    search: params.get('search') || '',
    category: params.get('category') || '',
    state: params.get('state') || '',
    minPrice: '',
    maxPrice: '',
    farmingMethod: '',
    available: 'true',
    sortBy: 'newest',
    page: 0,
  });

  useEffect(() => {
    categoryApi.listActive().then((r) => setCategories(r.data.data || [])).catch(() => {});
  }, []);

  const loadProducts = async (f = filters) => {
    setLoading(true);
    setError('');
    try {
      const query = {
        page: f.page,
        size: 12,
        sortBy: f.sortBy,
      };
      if (f.search.trim()) query.search = f.search.trim();
      if (f.category) query.category = f.category;
      if (f.state) query.state = f.state;
      if (f.minPrice) query.minPrice = f.minPrice;
      if (f.maxPrice) query.maxPrice = f.maxPrice;
      if (f.farmingMethod) query.farmingMethod = f.farmingMethod;
      if (f.available === 'true') query.available = true;
      if (f.available === 'false') query.available = false;

      const res = await productApi.search(query);
      setData(res.data.data);
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadProducts(filters);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [filters.page, filters.sortBy, filters.category, filters.state, filters.farmingMethod, filters.available]);

  const updateFilter = (k, v) => {
    setFilters((prev) => ({ ...prev, [k]: v, page: 0 }));
    if (k === 'category') {
      const next = new URLSearchParams(params);
      if (v) next.set('category', v); else next.delete('category');
      setParams(next);
    }
  };

  const resetFilters = () => {
    const clean = { search: '', category: '', state: '', minPrice: '', maxPrice: '', farmingMethod: '', available: 'true', sortBy: 'newest', page: 0 };
    setFilters(clean);
    setParams({});
    loadProducts(clean);
  };

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="mb-6 flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-3xl font-extrabold text-slate-900">Agriculture Marketplace</h1>
          <p className="mt-1 text-sm text-slate-500">
            {data.totalElements} farm-direct listings available • Filter by category, price, location & method
          </p>
        </div>
        <select
          className="input-field w-auto"
          value={filters.sortBy}
          onChange={(e) => updateFilter('sortBy', e.target.value)}
        >
          <option value="newest">Sort: Newest</option>
          <option value="price_asc">Price: Low to High</option>
          <option value="price_desc">Price: High to Low</option>
          <option value="rating">Top Rated</option>
          <option value="popular">Most Popular</option>
        </select>
      </div>

      <div className="grid gap-6 lg:grid-cols-4">
        {/* Filter Sidebar */}
        <aside className="card h-fit space-y-4 p-5">
          <div className="flex items-center justify-between">
            <h2 className="flex items-center gap-2 text-sm font-bold text-slate-900">
              <SlidersHorizontal className="h-4 w-4 text-brand-700" /> Filters
            </h2>
            <button onClick={resetFilters} className="inline-flex items-center gap-1 text-xs font-semibold text-slate-500 hover:text-brand-700">
              <RotateCcw className="h-3 w-3" /> Reset
            </button>
          </div>

          <form onSubmit={(e) => { e.preventDefault(); loadProducts({ ...filters, page: 0 }); }} className="space-y-3">
            <div>
              <label className="label-text">Search Produce</label>
              <div className="relative">
                <Search className="absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
                <input
                  value={filters.search}
                  onChange={(e) => setFilters((p) => ({ ...p, search: e.target.value }))}
                  placeholder="Crop, variety, district..."
                  className="input-field pl-9"
                />
              </div>
            </div>

            <div>
              <label className="label-text">Category</label>
              <select className="input-field" value={filters.category} onChange={(e) => updateFilter('category', e.target.value)}>
                <option value="">All Categories</option>
                {categories.map((c) => <option key={c.id} value={c.slug}>{c.name}</option>)}
              </select>
            </div>

            <div>
              <label className="label-text">State</label>
              <select className="input-field" value={filters.state} onChange={(e) => updateFilter('state', e.target.value)}>
                <option value="">All States</option>
                {INDIAN_STATES.map((s) => <option key={s} value={s}>{s}</option>)}
              </select>
            </div>

            <div className="grid grid-cols-2 gap-2">
              <div>
                <label className="label-text">Min ₹</label>
                <input type="number" min="0" className="input-field" value={filters.minPrice} onChange={(e) => setFilters((p) => ({ ...p, minPrice: e.target.value }))} />
              </div>
              <div>
                <label className="label-text">Max ₹</label>
                <input type="number" min="0" className="input-field" value={filters.maxPrice} onChange={(e) => setFilters((p) => ({ ...p, maxPrice: e.target.value }))} />
              </div>
            </div>

            <div>
              <label className="label-text">Farming Method</label>
              <select className="input-field" value={filters.farmingMethod} onChange={(e) => updateFilter('farmingMethod', e.target.value)}>
                <option value="">Any Method</option>
                {FARMING_METHODS.map((m) => <option key={m} value={m}>{prettyEnum(m)}</option>)}
              </select>
            </div>

            <div>
              <label className="label-text">Availability</label>
              <select className="input-field" value={filters.available} onChange={(e) => updateFilter('available', e.target.value)}>
                <option value="true">In Stock Only</option>
                <option value="">All Listings</option>
                <option value="false">Out of Stock</option>
              </select>
            </div>

            <button type="submit" className="btn-primary w-full">Apply Filters</button>
          </form>
        </aside>

        {/* Product Grid */}
        <div className="lg:col-span-3">
          <ErrorBanner message={error} onRetry={() => loadProducts(filters)} />
          {loading ? (
            <LoadingSpinner label="Fetching produce listings..." />
          ) : data.content.length === 0 ? (
            <EmptyState
              title="No matching produce found"
              description="Try loosening your price range, location, or search terms."
              action={<button onClick={resetFilters} className="btn-primary">Clear Filters</button>}
            />
          ) : (
            <>
              <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
                {data.content.map((p) => <ProductCard key={p.id} product={p} />)}
              </div>
              <Pagination
                page={data.page}
                totalPages={data.totalPages}
                onChange={(nextPage) => setFilters((p) => ({ ...p, page: nextPage }))}
              />
            </>
          )}
        </div>
      </div>
    </div>
  );
}
