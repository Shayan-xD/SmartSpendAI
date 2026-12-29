import React from 'react';
import { Animated, StyleSheet, Text, View } from 'react-native';
import Svg, { Circle, G } from 'react-native-svg';
import Icon from '../icons/Icon';
import useDrawIn from '../../hooks/useDrawIn';
import { colors, icons, type } from '../../theme';

const AnimatedCircle = Animated.createAnimatedComponent(Circle);

const THICKNESS = 5;

// Share of a goal that has been saved. Full rings turn sage and show a check.
// value is a percentage, clamped to 0-100.
const ProgressRing = ({ value, size = 52, play = true }) => {
  const pct = Math.min(Math.max(Number(value) || 0, 0), 100);
  const done = pct >= 100;
  const progress = useDrawIn(play);
  const radius = (size - THICKNESS) / 2;
  const length = 2 * Math.PI * radius;
  const color = done ? colors.success : colors.accent;
  const circle = { cx: size / 2, cy: size / 2, r: radius, fill: 'none' };

  return (
    <View
      style={[styles.wrap, { width: size, height: size }]}
      accessibilityRole="progressbar"
      accessibilityValue={{ min: 0, max: 100, now: Math.floor(pct) }}
    >
      <Svg width={size} height={size} style={StyleSheet.absoluteFill}>
        <G rotation={-90} origin={`${size / 2}, ${size / 2}`}>
          <Circle
            {...circle}
            stroke={colors.hairline}
            strokeWidth={THICKNESS}
          />
          {pct > 0 && (
            <AnimatedCircle
              {...circle}
              stroke={color}
              strokeWidth={THICKNESS}
              strokeLinecap={done ? 'butt' : 'round'}
              strokeDasharray={[length, length]}
              strokeDashoffset={progress.interpolate({
                inputRange: [0, 1],
                outputRange: [length, length * (1 - pct / 100)],
              })}
            />
          )}
        </G>
      </Svg>
      {done ? (
        <Icon name="check" size={icons.md} color={color} />
      ) : (
        <Text style={styles.label}>{Math.floor(pct)}%</Text>
      )}
    </View>
  );
};

const styles = StyleSheet.create({
  wrap: { alignItems: 'center', justifyContent: 'center' },
  label: {
    ...type.caption,
    fontVariant: ['tabular-nums'],
    color: colors.text,
  },
});

export default ProgressRing;
