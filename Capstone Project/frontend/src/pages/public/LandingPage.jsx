import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ArrowRight, ShieldCheck, Truck, TrendingUp, Sprout, Search, Leaf, Users, Star,
} from 'lucide-react';
import { categoryApi, productApi, farmerApi } from '../../api/services';
import ProductCard from '../../components/ProductCard';

export default function LandingPage() {
  const [categories, setCategories] = useState([]);
  const [products, setProducts] = useState([]);
  const [farmers, setFarmers] = useState([]);
  const [search, setSearch] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    categoryApi.listActive().then((r) => setCategories(r.data.data || [])).catch(() => {});
    productApi.search({ size: 8, sortBy: 'newest', available: true })
      .then((r) => setProducts(r.data.data?.content || [])).catch(() => {});
    farmerApi.list({ status: 'VERIFIED', size: 4 })
      .then((r) => setFarmers(r.data.data?.content || [])).catch(() => {});
  }, []);

  const handleSearch = (e) => {
    e.preventDefault();
    navigate(`/marketplace${search.trim() ? `?search=${encodeURIComponent(search.trim())}` : ''}`);
  };

  return (
    <div>
      {/* Hero */}
      <section className="relative overflow-hidden bg-gradient-to-br from-brand-950 via-brand-900 to-brand-800 text-white">
        <div className="mx-auto grid max-w-7xl items-center gap-10 px-4 py-16 sm:px-6 lg:grid-cols-2 lg:px-8 lg:py-24">
          <div>
            <span className="inline-flex items-center gap-1.5 rounded-full border border-brand-400/30 bg-brand-800/60 px-3 py-1 text-xs font-semibold text-brand-200">
              <Leaf className="h-3.5 w-3.5" /> Zero Middlemen • Farm-Gate Transparency
            </span>
            <h1 className="mt-5 text-4xl font-extrabold leading-tight tracking-tight sm:text-5xl">
              Fresh Produce Direct From <span className="text-harvest-500">Trusted Farms</span> to Your Door
            </h1>
            <p className="mt-4 max-w-xl text-base leading-relaxed text-brand-100/90">
              Connect directly with verified farmers, compare live platform prices with sample mandi rates, order from multiple farms in a single checkout, and track every shipment.
            </p>

            <form onSubmit={handleSearch} className="mt-7 flex max-w-lg items-center rounded-2xl bg-white p-1.5 shadow-xl">
              <Search className="ml-3 h-5 w-5 text-slate-400" />
              <input
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search tomatoes, wheat, mangoes, turmeric..."
                className="w-full bg-transparent px-3 py-2 text-sm text-slate-900 placeholder-slate-400 focus:outline-none"
              />
              <button type="submit" className="btn-primary shrink-0 rounded-xl px-5 py-2.5">
                Search
              </button>
            </form>

            <div className="mt-6 flex flex-wrap gap-3">
              <Link to="/marketplace" className="inline-flex items-center gap-2 rounded-xl bg-harvest-500 px-5 py-2.5 text-sm font-bold text-slate-950 transition hover:bg-harvest-600 hover:text-white">
                Explore Marketplace <ArrowRight className="h-4 w-4" />
              </Link>
              <Link to="/register?role=FARMER" className="inline-flex items-center gap-2 rounded-xl border border-white/25 bg-white/10 px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-white/20">
                Join as a Farmer
              </Link>
            </div>
          </div>

          <div className="relative hidden lg:block">
            <img
              src="https://images.unsplash.com/photo-1542838132-92c53300491e?auto=format&fit=crop&w=1000&q=80"
              alt="Fresh agricultural harvest"
              className="aspect-[4/3] w-full rounded-3xl object-cover shadow-2xl ring-1 ring-white/10"
            />
            <div className="absolute -bottom-5 -left-5 rounded-2xl bg-white p-4 text-slate-900 shadow-xl">
              <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">Multi-Farmer Checkout</p>
              <p className="mt-0.5 text-lg font-extrabold text-brand-800">Direct Trade</p>
              <p className="text-xs text-slate-500">Separate farm-wise fulfillment & tracking</p>
            </div>
          </div>
        </div>
      </section>

      {/* Value Props */}
      <section className="mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8">
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {[
            { icon: Sprout, title: 'Direct from Farmers', desc: 'Fair farm-gate pricing for growers, fresher produce for buyers.' },
            { icon: ShieldCheck, title: 'Verified Farms', desc: 'Admin-verified farmer profiles and moderated produce listings.' },
            { icon: Truck, title: 'Seller-wise Tracking', desc: 'Split suborders with shipment tracking timelines per farm.' },
            { icon: TrendingUp, title: 'Market Price Reference', desc: 'Compare listing prices against sample mandi trends.' },
          ].map(({ icon: Icon, title, desc }) => (
            <div key={title} className="card p-5">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-brand-50 text-brand-700">
                <Icon className="h-5 w-5" />
              </div>
              <h3 className="mt-3 text-sm font-bold text-slate-900">{title}</h3>
              <p className="mt-1 text-xs leading-relaxed text-slate-500">{desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Categories */}
      {categories.length > 0 && (
        <section className="mx-auto max-w-7xl px-4 py-6 sm:px-6 lg:px-8">
          <div className="mb-5 flex items-end justify-between">
            <div>
              <h2 className="text-2xl font-extrabold text-slate-900">Browse by Category</h2>
              <p className="text-sm text-slate-500">Explore seasonal harvests across India</p>
            </div>
            <Link to="/marketplace" className="text-sm font-semibold text-brand-700 hover:underline">
              View all →
            </Link>
          </div>
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-4 lg:grid-cols-7">
            {categories.map((cat) => (
              <Link
                key={cat.id}
                to={`/marketplace?category=${cat.slug}`}
                className="card flex flex-col items-center p-4 text-center transition hover:border-brand-400 hover:bg-brand-50/50"
              >
                <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-brand-100 text-brand-800">
                  <Sprout className="h-5 w-5" />
                </div>
                <span className="mt-2.5 text-xs font-bold text-slate-800">{cat.name}</span>
              </Link>
            ))}
          </div>
        </section>
      )}

      {/* Latest Produce */}
      <section className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
        <div className="mb-5 flex items-end justify-between">
          <div>
            <h2 className="text-2xl font-extrabold text-slate-900">Fresh From Our Farms</h2>
            <p className="text-sm text-slate-500">Live listings pulled directly from our Spring Boot backend</p>
          </div>
          <Link to="/marketplace" className="btn-secondary text-xs">
            View Full Marketplace
          </Link>
        </div>
        {products.length === 0 ? (
          <div className="card p-10 text-center text-sm text-slate-500">
            Start the Spring Boot backend to see live farm listings here.
          </div>
        ) : (
          <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
            {products.map((p) => <ProductCard key={p.id} product={p} />)}
          </div>
        )}
      </section>

      {/* Featured Verified Farmers */}
      {farmers.length > 0 && (
        <section className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
          <h2 className="mb-5 text-2xl font-extrabold text-slate-900">Verified Farm Partners</h2>
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {farmers.map((f) => (
              <Link key={f.id} to={`/farmers/${f.id}`} className="card p-5 transition hover:border-brand-400 hover:shadow-md">
                <div className="flex items-center gap-3">
                  <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-brand-100 text-brand-800">
                    <Users className="h-5 w-5" />
                  </div>
                  <div className="min-w-0">
                    <h3 className="truncate text-sm font-bold text-slate-900">{f.farmName}</h3>
                    <p className="truncate text-xs text-slate-500">{f.district}, {f.state}</p>
                  </div>
                </div>
                <p className="mt-3 line-clamp-2 text-xs text-slate-500">{f.description}</p>
                <div className="mt-3 flex items-center justify-between text-xs font-semibold text-slate-700">
                  <span>{f.productCount} products</span>
                  <span className="inline-flex items-center gap-1 text-amber-700">
                    <Star className="h-3.5 w-3.5 fill-amber-400 text-amber-400" />
                    {Number(f.avgRating || 0).toFixed(1)}
                  </span>
                </div>
              </Link>
            ))}
          </div>
        </section>
      )}
    </div>
  );
}
