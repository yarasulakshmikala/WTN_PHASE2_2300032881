import { useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  Sprout, LayoutDashboard, Package, PlusCircle, ClipboardList, ShoppingCart,
  Heart, MapPin, Star, Bell, User, Users, ShieldCheck, TrendingUp, Truck,
  LogOut, Menu, X, Store,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useAppData } from '../context/AppDataContext';

const BUYER_LINKS = [
  { to: '/buyer/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/marketplace', label: 'Marketplace', icon: Store },
  { to: '/cart', label: 'Shopping Cart', icon: ShoppingCart },
  { to: '/wishlist', label: 'Wishlist', icon: Heart },
  { to: '/orders', label: 'My Orders', icon: ClipboardList },
  { to: '/track', label: 'Track Delivery', icon: Truck },
  { to: '/reviews', label: 'My Reviews', icon: Star },
  { to: '/addresses', label: 'Addresses', icon: MapPin },
  { to: '/notifications', label: 'Notifications', icon: Bell },
  { to: '/profile', label: 'Profile', icon: User },
];

const FARMER_LINKS = [
  { to: '/farmer/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/farmer/products', label: 'My Products', icon: Package },
  { to: '/farmer/products/new', label: 'Add Product', icon: PlusCircle },
  { to: '/farmer/orders', label: 'Farmer Orders', icon: ClipboardList },
  { to: '/market-prices', label: 'Market Prices', icon: TrendingUp },
  { to: '/notifications', label: 'Notifications', icon: Bell },
  { to: '/profile', label: 'Farm & Profile', icon: User },
];

const ADMIN_LINKS = [
  { to: '/admin/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/admin/users', label: 'User Management', icon: Users },
  { to: '/admin/products', label: 'Product Moderation', icon: ShieldCheck },
  { to: '/admin/orders', label: 'All Orders', icon: ClipboardList },
  { to: '/admin/market-prices', label: 'Market Prices', icon: TrendingUp },
  { to: '/notifications', label: 'Notifications', icon: Bell },
  { to: '/profile', label: 'Profile', icon: User },
];

export default function DashboardLayout() {
  const { user, logout } = useAuth();
  const { unreadCount, cartCount } = useAppData();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const navigate = useNavigate();

  const links = user?.role === 'ADMIN' ? ADMIN_LINKS : user?.role === 'FARMER' ? FARMER_LINKS : BUYER_LINKS;

  const handleLogout = async () => {
    await logout();
    navigate('/');
  };

  const renderNav = () => (
    <div className="flex h-full flex-col">
      <div className="flex h-16 items-center justify-between border-b border-slate-200 px-5">
        <Link to="/" className="flex items-center gap-2">
          <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-brand-700 text-white">
            <Sprout className="h-5 w-5" />
          </div>
          <span className="text-base font-extrabold text-slate-900">
            Agri<span className="text-brand-700">Connect</span>
          </span>
        </Link>
        <button className="lg:hidden" onClick={() => setSidebarOpen(false)}>
          <X className="h-5 w-5 text-slate-500" />
        </button>
      </div>

      <div className="px-4 py-3">
        <span className="inline-flex rounded-full bg-brand-50 px-2.5 py-0.5 text-[11px] font-bold uppercase tracking-wider text-brand-800">
          {user?.role} Console
        </span>
      </div>

      <nav className="flex-1 space-y-1 overflow-y-auto px-3 pb-4">
        {links.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.to}
              to={item.to}
              onClick={() => setSidebarOpen(false)}
              className={({ isActive }) =>
                `flex items-center justify-between rounded-xl px-3.5 py-2.5 text-sm font-semibold transition ${
                  isActive
                    ? 'bg-brand-700 text-white shadow-sm'
                    : 'text-slate-600 hover:bg-brand-50 hover:text-brand-800'
                }`
              }
            >
              <span className="flex items-center gap-2.5">
                <Icon className="h-4 w-4" />
                {item.label}
              </span>
              {item.to === '/notifications' && unreadCount > 0 && (
                <span className="rounded-full bg-red-600 px-1.5 py-0.5 text-[10px] font-bold text-white">
                  {unreadCount}
                </span>
              )}
              {item.to === '/cart' && cartCount > 0 && (
                <span className="rounded-full bg-harvest-600 px-1.5 py-0.5 text-[10px] font-bold text-white">
                  {cartCount}
                </span>
              )}
            </NavLink>
          );
        })}
      </nav>

      <div className="border-t border-slate-200 p-3">
        <Link to="/" className="mb-1 flex items-center gap-2.5 rounded-xl px-3.5 py-2 text-sm font-medium text-slate-600 hover:bg-slate-100">
          <Store className="h-4 w-4" /> Back to Storefront
        </Link>
        <button
          onClick={handleLogout}
          className="flex w-full items-center gap-2.5 rounded-xl px-3.5 py-2 text-sm font-semibold text-red-600 hover:bg-red-50"
        >
          <LogOut className="h-4 w-4" /> Logout
        </button>
      </div>
    </div>
  );

  return (
    <div className="flex min-h-screen bg-[#f6f8f6]">
      <aside className="hidden w-64 shrink-0 border-r border-slate-200 bg-white lg:block">
        <div className="sticky top-0 h-screen">{renderNav()}</div>
      </aside>

      {sidebarOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden">
          <div className="fixed inset-0 bg-slate-900/40" onClick={() => setSidebarOpen(false)} />
          <aside className="relative z-10 w-64 bg-white shadow-xl">{renderNav()}</aside>
        </div>
      )}

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-slate-200 bg-white/95 px-4 backdrop-blur sm:px-6">
          <div className="flex items-center gap-3">
            <button onClick={() => setSidebarOpen(true)} className="rounded-lg p-1.5 text-slate-600 hover:bg-slate-100 lg:hidden">
              <Menu className="h-5 w-5" />
            </button>
            <div className="text-sm font-semibold text-slate-700">
              Welcome back, <span className="font-bold text-slate-900">{user?.fullName}</span>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <Link to="/notifications" className="relative rounded-xl p-2 text-slate-600 hover:bg-slate-100">
              <Bell className="h-5 w-5" />
              {unreadCount > 0 && (
                <span className="absolute right-1 top-1 h-2 w-2 rounded-full bg-red-600" />
              )}
            </Link>
            <Link to="/profile" className="flex h-9 w-9 items-center justify-center rounded-full bg-brand-100 text-sm font-bold text-brand-800">
              {user?.fullName?.[0]?.toUpperCase() || 'U'}
            </Link>
          </div>
        </header>

        <main className="mx-auto w-full max-w-7xl flex-1 p-4 sm:p-6 lg:p-8">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
