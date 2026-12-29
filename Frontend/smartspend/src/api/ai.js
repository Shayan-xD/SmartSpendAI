import { BASE_URL } from './client';

// AI endpoint returns plain text, not JSON
// So we bypass the apiRequest wrapper and use fetch directly
export const sendMessageApi = async (message, token) => {
  const response = await fetch(
    `${BASE_URL}/api/ai/chat?message=${encodeURIComponent(message)}`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
    }
  );

  if (!response.ok) {
    throw new Error('Failed to get AI response');
  }

  // Use .text() not .json() — backend returns a plain string
  return response.text();
};