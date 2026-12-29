import { apiRequest } from './client';

// GET /api/dashboard?userId={id} → returns full DashboardResponse
export const getDashboardApi = (userId, token) =>
  apiRequest(`/api/dashboard?userId=${userId}`, {}, token);