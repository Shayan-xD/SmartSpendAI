import { useCallback, useRef, useState } from 'react';
import { useFocusEffect } from '@react-navigation/native';
import Toast from 'react-native-toast-message';
import { useAuth } from '../context/AuthContext';

/**
 * Loads a screen's data, and quietly reloads it each time the screen is opened,
 * so records added in the chat show up without pulling to refresh.
 *
 * load(token) must be defined outside the component. data stays null until a load
 * succeeds, which is how screens tell a failed load from an empty list.
 */
const useLoad = load => {
  const { token } = useAuth();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const latest = useRef(0);

  const run = useCallback(
    async (byUser = false) => {
      latest.current += 1;
      const id = latest.current;
      if (byUser) setRefreshing(true);
      try {
        const result = await load(token);
        if (id === latest.current) setData(result);
      } catch (error) {
        if (byUser) Toast.show({ type: 'error', text1: error.message });
      } finally {
        if (id === latest.current) {
          setLoading(false);
          setRefreshing(false);
        }
      }
    },
    [load, token],
  );

  useFocusEffect(
    useCallback(() => {
      run();
    }, [run]),
  );

  const refresh = useCallback(() => run(true), [run]);

  return { data, loading, refreshing, refresh };
};

export default useLoad;
