export const paths = {
  catalog: '/catalog',
  productDetail: (id) => `/catalog/${id}`,
  login: '/login',
  register: '/register',
  forgotPassword: '/forgot-password',
  resetPassword: '/reset-password',
  profile: '/profile',
  cart: '/cart',
  checkout: '/checkout',
  orders: '/orders',
  orderDetail: (orderId) => `/orders/${orderId}`,
};
