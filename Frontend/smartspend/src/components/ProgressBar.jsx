import React, { useEffect, useState } from 'react';
import {
  Animated,
  Easing,
  StyleSheet,
  View,
  useAnimatedValue,
} from 'react-native';
import useReducedMotion from '../hooks/useReducedMotion';
import { colors, layout, motion, radii } from '../theme';

const TONES = {
  accent: colors.accent,
  success: colors.success,
  warning: colors.warning,
  danger: colors.danger,
};

// value is a percentage; the fill is clamped to 0-100 and slides in from the left.
const ProgressBar = ({ value, tone = 'accent', style }) => {
  const pct = Math.min(Math.max(Number(value) || 0, 0), 100);
  const reduced = useReducedMotion();
  const fill = useAnimatedValue(0);
  const [width, setWidth] = useState(0);

  useEffect(() => {
    if (!width) return undefined;
    if (reduced) {
      fill.setValue(pct);
      return undefined;
    }
    const animation = Animated.timing(fill, {
      toValue: pct,
      duration: motion.slow,
      easing: Easing.out(Easing.cubic),
      useNativeDriver: true,
    });
    animation.start();
    return () => animation.stop();
  }, [fill, pct, reduced, width]);

  const translateX = fill.interpolate({
    inputRange: [0, 100],
    outputRange: [-width, 0],
  });

  return (
    <View
      style={[styles.track, style]}
      onLayout={event => setWidth(event.nativeEvent.layout.width)}
      accessibilityRole="progressbar"
      accessibilityValue={{ min: 0, max: 100, now: Math.round(pct) }}
    >
      {width > 0 && (
        <Animated.View
          style={[
            styles.fill,
            { backgroundColor: TONES[tone], transform: [{ translateX }] },
          ]}
        />
      )}
    </View>
  );
};

const styles = StyleSheet.create({
  track: {
    height: layout.bar,
    borderRadius: radii.full,
    backgroundColor: colors.hairline,
    overflow: 'hidden',
  },
  fill: { width: '100%', height: '100%', borderRadius: radii.full },
});

export default ProgressBar;
