import { apiRequest } from './client';

export const getAllSavingGoalsApi = (userId, token) =>
  apiRequest(`/api/saving-goals?userId=${userId}`, {}, token);

export const deleteSavingGoalApi = (userId, goalId, token) =>
  apiRequest(`/api/saving-goals/${goalId}?userId=${userId}`, { method: 'DELETE' }, token);