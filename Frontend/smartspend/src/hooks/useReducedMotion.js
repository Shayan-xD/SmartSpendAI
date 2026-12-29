import { useSyncExternalStore } from 'react';
import { AccessibilityInfo } from 'react-native';

// Follows the phone's "reduce motion" / "remove animations" setting.
// One listener is shared by every component that asks.
let reduced = false;
const listeners = new Set();

const update = value => {
  if (value === reduced) return;
  reduced = value;
  listeners.forEach(listener => listener());
};

AccessibilityInfo.isReduceMotionEnabled()
  .then(update)
  .catch(() => {});
AccessibilityInfo.addEventListener('reduceMotionChanged', update);

const subscribe = listener => {
  listeners.add(listener);
  return () => listeners.delete(listener);
};
const getSnapshot = () => reduced;

const useReducedMotion = () => useSyncExternalStore(subscribe, getSnapshot);

export default useReducedMotion;
