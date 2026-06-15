import { translateApiMessage } from '../utils/apiMessages.js';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';
const TIMEOUT_MS = 10000;

let unauthorizedHandler = null;

export function setUnauthorizedHandler(handler) {
  unauthorizedHandler = handler;
}

class ApiError extends Error {
  constructor(message, status, data) {
    super(message);
    this.status = status;
    this.data = data;
  }
}

async function request(method, path, body, token) {
  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), TIMEOUT_MS);

  const headers = { 'Content-Type': 'application/json' };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  try {
    const response = await fetch(`${API_BASE_URL}${path}`, {
      method,
      headers,
      body: body ? JSON.stringify(body) : undefined,
      signal: controller.signal,
    });

    const contentType = response.headers.get('content-type');
    const data = contentType?.includes('application/json')
      ? await response.json()
      : null;

    if (!response.ok) {
      if (response.status === 401 && token && unauthorizedHandler) {
        unauthorizedHandler();
      }
      const rawMessage = data?.message
        || (response.status === 401 ? 'Invalid credentials.' : 'Request failed.');
      const message = translateApiMessage(rawMessage);
      if (data?.fieldErrors?.length) {
        data.fieldErrors = data.fieldErrors.map((fieldError) => ({
          ...fieldError,
          message: translateApiMessage(fieldError.message),
        }));
      }
      throw new ApiError(message, response.status, data);
    }

    return data;
  } catch (error) {
    if (error.name === 'AbortError') {
      throw new ApiError(translateApiMessage('Request timed out. Please try again.'), 408, null);
    }
    throw error;
  } finally {
    clearTimeout(timeoutId);
  }
}

export const httpClient = {
  get: (path, token) => request('GET', path, null, token),
  post: (path, body, token) => request('POST', path, body, token),
  put: (path, body, token) => request('PUT', path, body, token),
  delete: (path, token) => request('DELETE', path, null, token),
};
