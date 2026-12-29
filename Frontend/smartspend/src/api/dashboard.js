import { apiRequest } from './client';

// GET /api/dashboard → returns full DashboardResponse
export const getDashboardApi = (token) =>
  apiRequest('/api/dashboard', {}, token);