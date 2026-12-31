import { useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  Sprout, ShoppingCart, Bell, Menu, X, User, LogOut, LayoutDashboard, Heart,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useAppData } from '../context/AppDataContext';

export default function PublicLayout() {
  const { user, isAuthenticated, isBuyer, dashboardPath, logout } = useAuth();
  const { cartCount, unreadCount } = useAppData();
  const [mobileOpen, setMobileOpen] = useState(false);
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/');
  };

  const navLinkCls = ({ isActive }) =>
    `text-sm font-semibold transition ${isActive ? 'text-brand-700' : 'text-slate-600 hover:text-brand-700'}`;

  return (
    <div className="flex min-h-screen flex-col">
      <header className="sticky top-0 z-40 border-b border-slate-200/80 bg-white/95 backdrop-blur">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
          <Link to="/" className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-brand-700 text-white shadow-sm">
              <Sprout className="h-5 w-5" />
            </div>
            <div className="leading-tight">
              <span className="text-lg font-extrabold tracking-tight text-slate-900">
                Agri<span className="text-brand-700">Connect</span>
              </span>
              <p className="hidden text-[10px] font-semibold uppercase tracking-wider text-slate-400 sm:block">
                Direct Farm Marketplace
              </p>
            </div>
          </Link>

          <nav className="hidden items-center gap-6 md:flex">
            <NavLink to="/" end className={navLinkCls}>Home</NavLink>
            <NavLink to="/marketplace" className={navLinkCls}>Marketplace</NavLink>
            <NavLink to="/market-prices" className={navLinkCls}>Market Prices</NavLink>
            <NavLink to="/track" className={navLinkCls}>Track Order</NavLink>
            <NavLink to="/about" className={navLinkCls}>About</NavLink>
            <NavLink to="/contact" className={navLinkCls}>Contact</NavLink>
          </nav>

          <div className="hidden items-center gap-2.5 md:flex">
            {isAuthenticated ? (
              <>
                {isBuyer && (
                  <>
                    <Link to="/wishlist" className="relative rounded-xl p-2 text-slate-600 hover:bg-slate-100 hover:text-brand-700" title="Wishlist">
                      <Heart className="h-5 w-5" />
                    </Link>
                    <Link to="/cart" className="relative rounded-xl p-2 text-slate-600 hover:bg-slate-100 hover:text-brand-700" title="Cart">
                      <ShoppingCart className="h-5 w-5" />
                      {cartCount > 0 && (
                        <span className="absolute -right-0.5 -top-0.5 flex h-4 min-w-[16px] items-center justify-center rounded-full bg-harvest-600 px-1 text-[10px] font-bold text-white">
                          {cartCount}
                        </span>
                      )}
                    </Link>
                  </>
                )}
                <Link to="/notifications" className="relative rounded-xl p-2 text-slate-600 hover:bg-slate-100 hover:text-brand-700" title="Notifications">
                  <Bell className="h-5 w-5" />
                  {unreadCount > 0 && (
                    <span className="absolute -right-0.5 -top-0.5 flex h-4 min-w-[16px] items-center justify-center rounded-full bg-red-600 px-1 text-[10px] font-bold text-white">
                      {unreadCount}
                    </span>
                  )}
                </Link>
                <Link to={dashboardPath} className="btn-secondary py-2 text-xs">
                  <LayoutDashboard className="h-4 w-4 text-brand-700" />
                  Dashboard
                </Link>
                <Link to="/profile" className="rounded-xl p-2 text-slate-600 hover:bg-slate-100" title={user?.fullName}>
                  <User className="h-5 w-5" />
                </Link>
                <button onClick={handleLogout} className="rounded-xl p-2 text-slate-500 hover:bg-red-50 hover:text-red-600" title="Logout">
                  <LogOut className="h-5 w-5" />
                </button>
              </>
            ) : (
              <>
                <Link to="/login" className="btn-secondary py-2 text-sm">Log in</Link>
                <Link to="/register" className="btn-primary py-2 text-sm">Get Started</Link>
              </>
            )}
          </div>

          <button onClick={() => setMobileOpen(!mobileOpen)} className="rounded-xl p-2 text-slate-600 md:hidden">
            {mobileOpen ? <X className="h-6 w-6" /> : <Menu className="h-6 w-6" />}
          </button>
        </div>

        {mobileOpen && (
          <div className="border-t border-slate-100 bg-white px-4 py-4 md:hidden">
            <div className="flex flex-col gap-3">
              <Link to="/" onClick={() => setMobileOpen(false)} className="text-sm font-semibold text-slate-700">Home</Link>
              <Link to="/marketplace" onClick={() => setMobileOpen(false)} className="text-sm font-semibold text-slate-700">Marketplace</Link>
              <Link to="/market-prices" onClick={() => setMobileOpen(false)} className="text-sm font-semibold text-slate-700">Market Prices</Link>
              <Link to="/track" onClick={() => setMobileOpen(false)} className="text-sm font-semibold text-slate-700">Track Order</Link>
              <Link to="/about" onClick={() => setMobileOpen(false)} className="text-sm font-semibold text-slate-700">About</Link>
              <Link to="/contact" onClick={() => setMobileOpen(false)} className="text-sm font-semibold text-slate-700">Contact</Link>
              <div className="mt-2 flex flex-col gap-2 border-t border-slate-100 pt-3">
                {isAuthenticated ? (
                  <>
                    <Link to={dashboardPath} onClick={() => setMobileOpen(false)} className="btn-primary w-full">Go to Dashboard</Link>
                    {isBuyer && <Link to="/cart" onClick={() => setMobileOpen(false)} className="btn-secondary w-full">Cart ({cartCount})</Link>}
                    <button onClick={handleLogout} className="btn-secondary w-full text-red-600">Logout</button>
                  </>
                ) : (
                  <>
                    <Link to="/login" onClick={() => setMobileOpen(false)} className="btn-secondary w-full">Log in</Link>
                    <Link to="/register" onClick={() => setMobileOpen(false)} className="btn-primary w-full">Register</Link>
                  </>
                )}
              </div>
            </div>
          </div>
        )}
      </header>

      <main className="flex-1">
        <Outlet />
      </main>

      <footer className="mt-16 border-t border-slate-200 bg-brand-950 text-slate-300">
        <div className="mx-auto grid max-w-7xl gap-8 px-4 py-12 sm:grid-cols-2 sm:px-6 lg:grid-cols-4 lg:px-8">
          <div>
            <div className="flex items-center gap-2 text-white">
              <Sprout className="h-6 w-6 text-brand-400" />
              <span className="text-lg font-extrabold">AgriConnect</span>
            </div>
            <p className="mt-3 text-sm leading-relaxed text-slate-400">
              Direct farmer-to-buyer online trading platform connecting growers, retailers, wholesalers, and households with transparent pricing.
            </p>
          </div>
          <div>
            <h4 className="text-xs font-bold uppercase tracking-wider text-white">Marketplace</h4>
            <ul className="mt-3 space-y-2 text-sm">
              <li><Link to="/marketplace" className="hover:text-brand-300">Browse Produce</Link></li>
              <li><Link to="/market-prices" className="hover:text-brand-300">Mandi Price Info (Sample)</Link></li>
              <li><Link to="/track" className="hover:text-brand-300">Track Shipment</Link></li>
              <li><Link to="/register" className="hover:text-brand-300">Sell as a Farmer</Link></li>
            </ul>
          </div>
          <div>
            <h4 className="text-xs font-bold uppercase tracking-wider text-white">Company</h4>
            <ul className="mt-3 space-y-2 text-sm">
              <li><Link to="/about" className="hover:text-brand-300">About Us</Link></li>
              <li><Link to="/contact" className="hover:text-brand-300">Contact Us</Link></li>
              <li><Link to="/faq" className="hover:text-brand-300">FAQ</Link></li>
            </ul>
          </div>
          <div>
            <h4 className="text-xs font-bold uppercase tracking-wider text-white">Legal & Notice</h4>
            <ul className="mt-3 space-y-2 text-sm">
              <li><Link to="/privacy" className="hover:text-brand-300">Privacy Policy</Link></li>
              <li><Link to="/terms" className="hover:text-brand-300">Terms & Conditions</Link></li>
            </ul>
            <p className="mt-3 text-xs text-slate-400">
              Demo notice: Online payments are simulated, tracking uses mock logistics, and seeded mandi prices are sample data.
            </p>
          </div>
        </div>
        <div className="border-t border-white/10 py-4 text-center text-xs text-slate-400">
          © {new Date().getFullYear()} AgriConnect — Direct Farmer to Buyer Agriculture Marketplace Platform.
        </div>
      </footer>
    </div>
  );
}
