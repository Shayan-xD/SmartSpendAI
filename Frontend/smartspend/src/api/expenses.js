import { apiRequest } from './client';

export const getAllExpensesApi = (userId, token) =>
  apiRequest(`/api/expenses?userId=${userId}`, {}, token);

export const deleteExpenseApi = (userId, expenseId, token) =>
  apiRequest(`/api/expenses/${expenseId}?userId=${userId}`, { method: 'DELETE' }, token);