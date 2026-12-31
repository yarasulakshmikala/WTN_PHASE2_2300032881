import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { AppDataProvider } from './context/AppDataContext';
import { ToastProvider } from './context/ToastContext';
import ProtectedRoute from './components/ProtectedRoute';
import PublicLayout from './layouts/PublicLayout';
import DashboardLayout from './layouts/DashboardLayout';

// Public & Auth
import LandingPage from './pages/public/LandingPage';
import MarketplacePage from './pages/public/MarketplacePage';
import ProductDetailsPage from './pages/public/ProductDetailsPage';
import FarmerProfilePage from './pages/public/FarmerProfilePage';
import LoginPage from './pages/auth/LoginPage';
import RegisterPage from './pages/auth/RegisterPage';
import ForgotPasswordPage from './pages/auth/ForgotPasswordPage';
import ResetPasswordPage from './pages/auth/ResetPasswordPage';

// Buyer
import BuyerDashboardPage from './pages/buyer/BuyerDashboardPage';
import CartPage from './pages/buyer/CartPage';
import WishlistPage from './pages/buyer/WishlistPage';
import CheckoutPage from './pages/buyer/CheckoutPage';
import PaymentResultPage from './pages/buyer/PaymentResultPage';
import BuyerOrdersPage from './pages/buyer/BuyerOrdersPage';
import OrderDetailsPage from './pages/buyer/OrderDetailsPage';
import DeliveryTrackingPage from './pages/buyer/DeliveryTrackingPage';
import AddressManagementPage from './pages/buyer/AddressManagementPage';
import ReviewsPage from './pages/buyer/ReviewsPage';

// Farmer
import FarmerDashboardPage from './pages/farmer/FarmerDashboardPage';
import FarmerProductsPage from './pages/farmer/FarmerProductsPage';
import ProductFormPage from './pages/farmer/ProductFormPage';
import FarmerOrdersPage from './pages/farmer/FarmerOrdersPage';

// Admin
import AdminDashboardPage from './pages/admin/AdminDashboardPage';
import AdminUsersPage from './pages/admin/AdminUsersPage';
import AdminProductsPage from './pages/admin/AdminProductsPage';
import AdminOrdersPage from './pages/admin/AdminOrdersPage';
import AdminMarketPricesPage from './pages/admin/AdminMarketPricesPage';

// Shared & Info
import MarketPricesPage from './pages/shared/MarketPricesPage';
import NotificationsPage from './pages/shared/NotificationsPage';
import UserProfilePage from './pages/shared/UserProfilePage';
import { AboutPage, ContactPage, FaqPage, PrivacyPage, TermsPage, NotFoundPage } from './pages/shared/StaticPages';

export default function App() {
  return (
    <BrowserRouter>
      <ToastProvider>
        <AuthProvider>
          <AppDataProvider>
            <Routes>
              {/* Public Storefront Routes */}
              <Route element={<PublicLayout />}>
                <Route path="/" element={<LandingPage />} />
                <Route path="/login" element={<LoginPage />} />
                <Route path="/register" element={<RegisterPage />} />
                <Route path="/forgot-password" element={<ForgotPasswordPage />} />
                <Route path="/reset-password" element={<ResetPasswordPage />} />
                <Route path="/marketplace" element={<MarketplacePage />} />
                <Route path="/products/:id" element={<ProductDetailsPage />} />
                <Route path="/farmers/:id" element={<FarmerProfilePage />} />
                <Route path="/market-prices" element={<MarketPricesPage />} />
                <Route path="/track" element={<DeliveryTrackingPage />} />
                <Route path="/track/:trackingNumber" element={<DeliveryTrackingPage />} />
                <Route path="/about" element={<AboutPage />} />
                <Route path="/contact" element={<ContactPage />} />
                <Route path="/faq" element={<FaqPage />} />
                <Route path="/privacy" element={<PrivacyPage />} />
                <Route path="/terms" element={<TermsPage />} />
                <Route path="/payment/result" element={<ProtectedRoute roles={['BUYER', 'ADMIN']}><PaymentResultPage /></ProtectedRoute>} />
              </Route>

              {/* Protected Console Routes */}
              <Route element={<ProtectedRoute><DashboardLayout /></ProtectedRoute>}>
                {/* Shared authenticated */}
                <Route path="/profile" element={<UserProfilePage />} />
                <Route path="/notifications" element={<NotificationsPage />} />
                <Route path="/orders/:id" element={<OrderDetailsPage />} />

                {/* Buyer Console */}
                <Route path="/buyer/dashboard" element={<ProtectedRoute roles={['BUYER']}><BuyerDashboardPage /></ProtectedRoute>} />
                <Route path="/cart" element={<ProtectedRoute roles={['BUYER']}><CartPage /></ProtectedRoute>} />
                <Route path="/wishlist" element={<ProtectedRoute roles={['BUYER']}><WishlistPage /></ProtectedRoute>} />
                <Route path="/checkout" element={<ProtectedRoute roles={['BUYER']}><CheckoutPage /></ProtectedRoute>} />
                <Route path="/orders" element={<ProtectedRoute roles={['BUYER']}><BuyerOrdersPage /></ProtectedRoute>} />
                <Route path="/addresses" element={<ProtectedRoute roles={['BUYER']}><AddressManagementPage /></ProtectedRoute>} />
                <Route path="/reviews" element={<ProtectedRoute roles={['BUYER']}><ReviewsPage /></ProtectedRoute>} />

                {/* Farmer Console */}
                <Route path="/farmer/dashboard" element={<ProtectedRoute roles={['FARMER']}><FarmerDashboardPage /></ProtectedRoute>} />
                <Route path="/farmer/products" element={<ProtectedRoute roles={['FARMER']}><FarmerProductsPage /></ProtectedRoute>} />
                <Route path="/farmer/products/new" element={<ProtectedRoute roles={['FARMER']}><ProductFormPage /></ProtectedRoute>} />
                <Route path="/farmer/products/:id/edit" element={<ProtectedRoute roles={['FARMER', 'ADMIN']}><ProductFormPage /></ProtectedRoute>} />
                <Route path="/farmer/orders" element={<ProtectedRoute roles={['FARMER']}><FarmerOrdersPage /></ProtectedRoute>} />

                {/* Admin Console */}
                <Route path="/admin/dashboard" element={<ProtectedRoute roles={['ADMIN']}><AdminDashboardPage /></ProtectedRoute>} />
                <Route path="/admin/users" element={<ProtectedRoute roles={['ADMIN']}><AdminUsersPage /></ProtectedRoute>} />
                <Route path="/admin/products" element={<ProtectedRoute roles={['ADMIN']}><AdminProductsPage /></ProtectedRoute>} />
                <Route path="/admin/orders" element={<ProtectedRoute roles={['ADMIN']}><AdminOrdersPage /></ProtectedRoute>} />
                <Route path="/admin/market-prices" element={<ProtectedRoute roles={['ADMIN']}><AdminMarketPricesPage /></ProtectedRoute>} />
              </Route>

              {/* 404 */}
              <Route element={<PublicLayout />}>
                <Route path="*" element={<NotFoundPage />} />
              </Route>
            </Routes>
          </AppDataProvider>
        </AuthProvider>
      </ToastProvider>
    </BrowserRouter>
  );
}
