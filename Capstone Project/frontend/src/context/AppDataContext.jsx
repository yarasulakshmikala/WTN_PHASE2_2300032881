import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { cartApi, notificationApi } from '../api/services';
import { useAuth } from './AuthContext';

const AppDataContext = createContext(null);

export function AppDataProvider({ children }) {
  const { user, isBuyer, isAuthenticated } = useAuth();
  const [cart, setCart] = useState(null);
  const [unreadCount, setUnreadCount] = useState(0);

  const refreshCart = useCallback(async () => {
    if (!isBuyer) {
      setCart(null);
      return;
    }
    try {
      const res = await cartApi.get();
      setCart(res.data.data);
    } catch {
      // Ignore silent background failure
    }
  }, [isBuyer]);

  const refreshNotifications = useCallback(async () => {
    if (!isAuthenticated) {
      setUnreadCount(0);
      return;
    }
    try {
      const res = await notificationApi.unreadCount();
      setUnreadCount(res.data.data.unreadCount || 0);
    } catch {
      // Ignore silent failure
    }
  }, [isAuthenticated]);

  useEffect(() => {
    refreshCart();
    refreshNotifications();
  }, [user?.id, refreshCart, refreshNotifications]);

  return (
    <AppDataContext.Provider
      value={{
        cart,
        setCart,
        cartCount: cart?.totalItemCount || 0,
        refreshCart,
        unreadCount,
        setUnreadCount,
        refreshNotifications,
      }}
    >
      {children}
    </AppDataContext.Provider>
  );
}

export const useAppData = () => useContext(AppDataContext);
