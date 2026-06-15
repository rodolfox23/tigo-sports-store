import { httpClient } from './httpClient';

export const authApi = {
  register: (data) => httpClient.post('/api/auth/register', data),
  login: (data) => httpClient.post('/api/auth/login', data),
  forgotPassword: (data) => httpClient.post('/api/auth/forgot-password', data),
  resetPassword: (data) => httpClient.post('/api/auth/reset-password', data),
};
