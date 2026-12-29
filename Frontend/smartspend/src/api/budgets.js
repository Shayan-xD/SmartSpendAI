import { apiRequest } from './client';

export const getAllBudgetsApi = (userId, token) =>
  apiRequest(`/api/budgets?userId=${userId}`, {}, token);