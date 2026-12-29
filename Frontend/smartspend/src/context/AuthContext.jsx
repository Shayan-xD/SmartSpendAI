import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useRef,
  useState,
} from 'react';
import AsyncStorage from '@react-native-async-storage/async-storage';
import Toast from 'react-native-toast-message';
import { setSessionExpiredHandler } from '../api/client';
import { getProfileApi } from '../api/users';
import { setCurrency } from '../utils/currency';

const AuthContext = createContext(null);

const TOKEN_KEY = 'smartspend_token';
const USER_KEY = 'smartspend_user';

export const AuthProvider = ({ children }) => {
  const [token, setToken] = useState(null);
  const [user, setUserState] = useState(null);
  const [loading, setLoading] = useState(true);
  const activeToken = useRef(null);

  // The currency is set first, so the render that follows already uses it.
  const applyUser = useCallback(nextUser => {
    setCurrency(nextUser?.currency);
    setUserState(nextUser);
  }, []);

  const applyToken = useCallback(nextToken => {
    activeToken.current = nextToken;
    setToken(nextToken);
  }, []);

  /** Shows and stores a changed profile: { id, name, email, currency }. */
  const updateUser = useCallback(
    async nextUser => {
      applyUser(nextUser);
      try {
        await AsyncStorage.setItem(USER_KEY, JSON.stringify(nextUser));
      } catch (e) {
        console.error('Failed to save profile:', e);
      }
    },
    [applyUser],
  );

  // Called after successful login or register
  // response shape: { token: string, user: { id, name, email, currency } }
  const login = async response => {
    try {
      await AsyncStorage.setItem(TOKEN_KEY, response.token);
    } catch (e) {
      console.error('Failed to save session:', e);
    }
    await updateUser(response.user);
    applyToken(response.token);
  };

  const logout = useCallback(async () => {
    applyToken(null);
    applyUser(null);
    try {
      await AsyncStorage.removeItem(TOKEN_KEY);
      await AsyncStorage.removeItem(USER_KEY);
    } catch (e) {
      console.error('Failed to clear session:', e);
    }
  }, [applyToken, applyUser]);

  // Tokens last a day. When one runs out, go back to sign in instead of failing on every screen.
  useEffect(() => {
    setSessionExpiredHandler(expiredToken => {
      if (expiredToken !== activeToken.current) return;
      logout();
      Toast.show({
        type: 'info',
        text1: 'Your session has ended. Sign in again.',
      });
    });
    return () => setSessionExpiredHandler(null);
  }, [logout]);

  // On app boot, restore the session, then refresh the profile in the background.
  useEffect(() => {
    const restoreSession = async () => {
      let storedToken = null;
      try {
        storedToken = await AsyncStorage.getItem(TOKEN_KEY);
        const storedUser = await AsyncStorage.getItem(USER_KEY);
        if (storedToken && storedUser) {
          applyUser(JSON.parse(storedUser));
          applyToken(storedToken);
        } else {
          storedToken = null;
        }
      } catch (e) {
        console.error('Failed to restore session:', e);
      } finally {
        setLoading(false);
      }

      if (!storedToken) return;
      try {
        const profile = await getProfileApi(storedToken);
        if (activeToken.current === storedToken) await updateUser(profile);
      } catch {
        // Offline: the stored profile is good enough.
      }
    };
    restoreSession();
  }, [applyToken, applyUser, updateUser]);

  return (
    <AuthContext.Provider
      value={{ token, user, loading, login, logout, updateUser }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used inside AuthProvider');
  return context;
};
