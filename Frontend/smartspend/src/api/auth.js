import { apiRequest } from './client';

// POST /api/auth/login → returns { token, user: { id, name, email } }
export const loginApi = (email, password) =>
  apiRequest('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
  });

// POST /api/auth/register → returns { token, user: { id, name, email } }
export const registerApi = (name, email, password) =>
  apiRequest('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify({ name, email, password }),
  });
