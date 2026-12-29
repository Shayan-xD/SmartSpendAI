import { apiRequest } from './client';

export const getAllSavingGoalsApi = (token) =>
  apiRequest('/api/saving-goals', {}, token);

export const deleteSavingGoalApi = (goalId, token) =>
  apiRequest(`/api/saving-goals/${goalId}`, { method: 'DELETE' }, token);