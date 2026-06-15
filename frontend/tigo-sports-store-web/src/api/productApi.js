import { httpClient } from './httpClient';

export const productApi = {
  list: (search) => {
    const query = search ? `?search=${encodeURIComponent(search)}` : '';
    return httpClient.get(`/api/products${query}`);
  },
  getById: (id) => httpClient.get(`/api/products/${id}`),
};
