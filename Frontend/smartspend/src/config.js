// The backend address, chosen by build type.
//
// Development builds (npm run android) use this computer through
// "adb reverse tcp:8080 tcp:8080". Release builds use the hosted backend:
// replace PROD_URL after hosting it. It must be HTTPS, because release builds
// block plain HTTP.
const DEV_URL = 'http://localhost:8080';
const PROD_URL = 'https://your-backend.example.com';

export const BASE_URL = __DEV__ ? DEV_URL : PROD_URL;
