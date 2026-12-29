import { apiRequest } from './client';

// GET /api/dashboard: month summary, budget overview, categories, goals, recent items
export const getDashboardApi = token => apiRequest('/api/dashboard', {}, token);

// GET /api/dashboard/insights: total balance, changes, 6-month history, daily spending
export const getInsightsApi = token =>
  apiRequest('/api/dashboard/insights', {}, token);
