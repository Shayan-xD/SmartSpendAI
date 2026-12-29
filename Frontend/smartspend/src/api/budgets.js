import { apiRequest } from './client';

export const getAllBudgetsApi = (token) =>
  apiRequest('/api/budgets', {}, token);