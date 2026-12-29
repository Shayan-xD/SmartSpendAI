import { request } from './client';

// The assistant answers in plain text, not JSON.
export const sendMessageApi = async (message, token) => {
  const response = await request(
    `/api/ai/chat?message=${encodeURIComponent(message)}`,
    {},
    token,
  );
  return response.text();
};
