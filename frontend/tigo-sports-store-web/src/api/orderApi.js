import { httpClient } from './httpClient';

export const orderApi = {
  checkout: (data, token) => httpClient.post('/api/orders/checkout', data, token),
  list: (token) => httpClient.get('/api/orders', token),
  getById: (orderId, token) => httpClient.get(`/api/orders/${orderId}`, token),
};
