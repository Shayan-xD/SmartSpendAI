import React from 'react';
import { Animated, Pressable, useAnimatedValue } from 'react-native';
import useReducedMotion from '../hooks/useReducedMotion';
import { motion } from '../theme';

const AnimatedPressable = Animated.createAnimatedComponent(Pressable);

// Press feedback for every button: dims and shrinks very slightly.
// With reduce motion on it only dims, with no transition.
const PressableScale = ({ children, style, ...rest }) => {
  const reduced = useReducedMotion();
  const press = useAnimatedValue(0);

  const animateTo = toValue => {
    if (reduced) {
      press.setValue(toValue);
      return;
    }
    Animated.timing(press, {
      toValue,
      duration: motion.fast,
      useNativeDriver: true,
    }).start();
  };

  const opacity = press.interpolate({
    inputRange: [0, 1],
    outputRange: [1, 0.8],
  });
  const scale = press.interpolate({
    inputRange: [0, 1],
    outputRange: [1, reduced ? 1 : motion.pressScale],
  });

  return (
    <AnimatedPressable
      accessibilityRole="button"
      {...rest}
      onPressIn={() => animateTo(1)}
      onPressOut={() => animateTo(0)}
      style={[style, { opacity, transform: [{ scale }] }]}
    >
      {children}
    </AnimatedPressable>
  );
};

export default PressableScale;
