import { apiRequest } from './client';

export const getAllExpensesApi = (token) =>
  apiRequest('/api/expenses', {}, token);

export const deleteExpenseApi = (expenseId, token) =>
  apiRequest(`/api/expenses/${expenseId}`, { method: 'DELETE' }, token);