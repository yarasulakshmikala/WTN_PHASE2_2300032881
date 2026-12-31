import api from './client';

export const authApi = {
  register: (payload) => api.post('/auth/register', payload),
  login: (payload) => api.post('/auth/login', payload),
  logout: () => api.post('/auth/logout'),
  me: () => api.get('/auth/me'),
  forgotPassword: (email) => api.post('/auth/forgot-password', { email }),
  resetPassword: (payload) => api.post('/auth/reset-password', payload),
};

export const userApi = {
  getProfile: () => api.get('/users/profile'),
  updateProfile: (payload) => api.put('/users/profile', payload),
  uploadAvatar: (file) => {
    const fd = new FormData();
    fd.append('file', file);
    return api.post('/users/profile/avatar', fd, { headers: { 'Content-Type': 'multipart/form-data' } });
  },
  getAddresses: () => api.get('/users/addresses'),
  createAddress: (payload) => api.post('/users/addresses', payload),
  updateAddress: (id, payload) => api.put(`/users/addresses/${id}`, payload),
  setDefaultAddress: (id) => api.put(`/users/addresses/${id}/default`),
  deleteAddress: (id) => api.delete(`/users/addresses/${id}`),
};

export const categoryApi = {
  listActive: () => api.get('/categories'),
  listAll: () => api.get('/categories/all'),
  create: (payload) => api.post('/categories', payload),
  update: (id, payload) => api.put(`/categories/${id}`, payload),
  remove: (id) => api.delete(`/categories/${id}`),
};

export const farmerApi = {
  list: (params) => api.get('/farmers', { params }),
  getPublic: (id) => api.get(`/farmers/${id}`),
  getMyProfile: () => api.get('/farmers/me/profile'),
  updateMyProfile: (payload) => api.put('/farmers/me/profile', payload),
  uploadPhoto: (file) => {
    const fd = new FormData();
    fd.append('file', file);
    return api.post('/farmers/me/photo', fd, { headers: { 'Content-Type': 'multipart/form-data' } });
  },
  getDashboard: () => api.get('/farmers/me/dashboard'),
};

export const productApi = {
  search: (params) => api.get('/products', { params }),
  getById: (id) => api.get(`/products/${id}`),
  getRelated: (id, limit = 4) => api.get(`/products/${id}/related`, { params: { limit } }),
  getMyProducts: (params) => api.get('/products/farmer/me', { params }),
  create: (payload) => api.post('/products', payload),
  update: (id, payload) => api.put(`/products/${id}`, payload),
  remove: (id) => api.delete(`/products/${id}`),
  uploadImage: (id, file, primary = false) => {
    const fd = new FormData();
    fd.append('file', file);
    return api.post(`/products/${id}/images?primary=${primary}`, fd, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  deleteImage: (id, imageId) => api.delete(`/products/${id}/images/${imageId}`),
};

export const cartApi = {
  get: () => api.get('/cart'),
  addItem: (productId, quantity) => api.post('/cart/items', { productId, quantity }),
  updateItem: (itemId, quantity) => api.put(`/cart/items/${itemId}`, { quantity }),
  removeItem: (itemId) => api.delete(`/cart/items/${itemId}`),
  clear: () => api.delete('/cart/clear'),
};

export const wishlistApi = {
  get: () => api.get('/wishlist'),
  add: (productId) => api.post(`/wishlist/items/${productId}`),
  remove: (productId) => api.delete(`/wishlist/items/${productId}`),
};

export const orderApi = {
  checkout: (payload) => api.post('/orders/checkout', payload),
  getMyOrders: (params) => api.get('/orders/my', { params }),
  getById: (id) => api.get(`/orders/${id}`),
  cancel: (id, reason) => api.post(`/orders/${id}/cancel`, { reason }),
  getFarmerOrders: (params) => api.get('/orders/seller/me', { params }),
  getSellerOrder: (sellerOrderId) => api.get(`/orders/seller/${sellerOrderId}`),
  updateSellerStatus: (sellerOrderId, payload) => api.patch(`/orders/seller/${sellerOrderId}/status`, payload),
};

export const paymentApi = {
  initiate: (orderId) => api.post(`/payments/orders/${orderId}/initiate`),
  verify: (paymentId, payload) => api.post(`/payments/${paymentId}/verify`, payload),
  getOrderPayments: (orderId) => api.get(`/payments/orders/${orderId}`),
  getMyPayments: (params) => api.get('/payments/my', { params }),
};

export const deliveryApi = {
  track: (trackingNumber) => api.get(`/deliveries/track/${encodeURIComponent(trackingNumber)}`),
  getBySellerOrder: (sellerOrderId) => api.get(`/deliveries/seller-order/${sellerOrderId}`),
  assign: (sellerOrderId, payload) => api.post(`/deliveries/seller-order/${sellerOrderId}/assign`, payload),
  addEvent: (deliveryId, payload) => api.post(`/deliveries/${deliveryId}/events`, payload),
};

export const marketPriceApi = {
  search: (params) => api.get('/market-prices', { params }),
  trends: (crop) => api.get('/market-prices/trends', { params: { crop } }),
  metadata: () => api.get('/market-prices/metadata'),
  create: (payload) => api.post('/market-prices', payload),
  update: (id, payload) => api.put(`/market-prices/${id}`, payload),
  remove: (id) => api.delete(`/market-prices/${id}`),
};

export const reviewApi = {
  getProductReviews: (productId, params) => api.get(`/reviews/product/${productId}`, { params }),
  getFarmerReviews: (farmerId, params) => api.get(`/reviews/farmer/${farmerId}`, { params }),
  getMyReviews: (params) => api.get('/reviews/my', { params }),
  create: (payload) => api.post('/reviews', payload),
  remove: (id) => api.delete(`/reviews/${id}`),
};

export const reportApi = {
  create: (productId, payload) => api.post(`/reports/products/${productId}`, payload),
  list: (params) => api.get('/reports', { params }),
  resolve: (id, payload) => api.patch(`/reports/${id}`, payload),
};

export const notificationApi = {
  list: (params) => api.get('/notifications', { params }),
  unreadCount: () => api.get('/notifications/unread-count'),
  markRead: (id) => api.patch(`/notifications/${id}/read`),
  markAllRead: () => api.patch('/notifications/read-all'),
};

export const contactApi = {
  submit: (payload) => api.post('/contact', payload),
};

export const adminApi = {
  dashboard: () => api.get('/admin/dashboard'),
  users: (params) => api.get('/admin/users', { params }),
  toggleUserStatus: (userId, active) => api.patch(`/admin/users/${userId}/status`, { active }),
  farmers: (params) => api.get('/admin/farmers', { params }),
  verifyFarmer: (farmerId, status, notes) => api.patch(`/admin/farmers/${farmerId}/verification`, { status, notes }),
  products: (params) => api.get('/admin/products', { params }),
  moderateProduct: (productId, status, notes) => api.patch(`/admin/products/${productId}/moderation`, { status, notes }),
  orders: (params) => api.get('/admin/orders', { params }),
  reviews: (params) => api.get('/admin/reviews', { params }),
  moderateReview: (reviewId, status, notes) => api.patch(`/admin/reviews/${reviewId}/moderation`, { status, notes }),
  contactMessages: (params) => api.get('/admin/contact-messages', { params }),
};
