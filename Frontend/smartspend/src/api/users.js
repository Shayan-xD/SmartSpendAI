import { apiRequest } from './client';

export const getProfileApi = token => apiRequest('/api/users/me', {}, token);

export const updateProfileApi = ({ name, currency }, token) =>
  apiRequest(
    '/api/users/me',
    { method: 'PUT', body: JSON.stringify({ name, currency }) },
    token,
  );

export const changePasswordApi = (currentPassword, newPassword, token) =>
  apiRequest(
    '/api/users/me/change-password',
    { method: 'POST', body: JSON.stringify({ currentPassword, newPassword }) },
    token,
  );
