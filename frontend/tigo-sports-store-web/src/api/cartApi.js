import { httpClient } from './httpClient';

export const cartApi = {
  get: (token) => httpClient.get('/api/cart', token),
  addItem: (data, token) => httpClient.post('/api/cart/items', data, token),
  updateItem: (itemId, data, token) => httpClient.put(`/api/cart/items/${itemId}`, data, token),
  removeItem: (itemId, token) => httpClient.delete(`/api/cart/items/${itemId}`, token),
};
