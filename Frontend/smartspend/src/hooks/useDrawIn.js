import { useEffect } from 'react';
import { Animated, Easing, useAnimatedValue } from 'react-native';
import useReducedMotion from './useReducedMotion';
import { motion } from '../theme';

/** Animated value that runs from 0 to 1 once, when play turns true. For drawing charts. */
const useDrawIn = (play = true, useNativeDriver = false) => {
  const reduced = useReducedMotion();
  const progress = useAnimatedValue(0);

  useEffect(() => {
    if (!play) return undefined;
    if (reduced) {
      progress.setValue(1);
      return undefined;
    }
    const animation = Animated.timing(progress, {
      toValue: 1,
      duration: motion.chart,
      easing: Easing.out(Easing.cubic),
      useNativeDriver,
    });
    animation.start();
    return () => animation.stop();
  }, [play, progress, reduced, useNativeDriver]);

  return progress;
};

export default useDrawIn;
