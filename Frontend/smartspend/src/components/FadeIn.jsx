import React, { useEffect } from 'react';
import { Animated, Easing, useAnimatedValue } from 'react-native';
import useReducedMotion from '../hooks/useReducedMotion';
import { motion } from '../theme';

// Fades its children in with a short upward slide, once, when they first appear.
const FadeIn = ({ children, style, distance = motion.rise }) => {
  const reduced = useReducedMotion();
  const progress = useAnimatedValue(0);

  useEffect(() => {
    if (reduced) {
      progress.setValue(1);
      return undefined;
    }
    const animation = Animated.timing(progress, {
      toValue: 1,
      duration: motion.base,
      easing: Easing.out(Easing.cubic),
      useNativeDriver: true,
    });
    animation.start();
    return () => animation.stop();
  }, [progress, reduced]);

  const translateY = progress.interpolate({
    inputRange: [0, 1],
    outputRange: [distance, 0],
  });

  return (
    <Animated.View
      style={[style, { opacity: progress, transform: [{ translateY }] }]}
    >
      {children}
    </Animated.View>
  );
};

export default FadeIn;
