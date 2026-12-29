import { BASE_URL } from '../config';

let onSessionExpired = null;

/** Called when the backend rejects a signed-in user's token. */
export const setSessionExpiredHandler = handler => {
  onSessionExpired = handler;
};

/** fetch with the backend address, the user's token and readable errors. */
export const request = async (endpoint, options = {}, token = null) => {
  let response;
  try {
    response = await fetch(`${BASE_URL}${endpoint}`, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        ...(token && { Authorization: `Bearer ${token}` }),
        ...options.headers,
      },
    });
  } catch {
    throw new Error("Can't reach the server. Check your connection.");
  }

  if (!response.ok) {
    if (response.status === 401 && token) {
      onSessionExpired?.(token);
      throw new Error('Your session has ended. Sign in again.');
    }
    let errorMessage = 'Something went wrong';
    try {
      const error = await response.json();
      errorMessage = error.message || errorMessage;
    } catch {}
    throw new Error(errorMessage);
  }

  return response;
};

export const apiRequest = async (endpoint, options, token) => {
  const response = await request(endpoint, options, token);
  // 204 has no body to parse.
  return response.status === 204 ? null : response.json();
};
