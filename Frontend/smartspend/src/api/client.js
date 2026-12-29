export const BASE_URL = 'http://localhost:8080'; // Android emulator → localhost
// For physical device, replace with your machine's local IP e.g. http://192.168.x.x:8080

export const apiRequest = async (endpoint, options = {}, token = null) => {
  const headers = {
    'Content-Type': 'application/json',
    ...(token && { Authorization: `Bearer ${token}` }),
    ...options.headers,
  };

  const response = await fetch(`${BASE_URL}${endpoint}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    let errorMessage = 'Something went wrong';
    try {
      const error = await response.json();
      errorMessage = error.message || errorMessage;
    } catch (_) {}
    throw new Error(errorMessage);
  }

  return response.json();
};
