import { httpClient } from './httpClient';

export const userApi = {
  getProfile: (token) => httpClient.get('/api/users/me', token),
  updateProfile: (data, token) => httpClient.put('/api/users/me', data, token),
};
