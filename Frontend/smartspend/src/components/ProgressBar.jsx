import React from 'react';
import { View, StyleSheet } from 'react-native';
import { colors, radii } from '../theme';

const TONES = {
  neutral: colors.textSecondary,
  accent: colors.accent,
  income: colors.income,
  warning: colors.warning,
  expense: colors.expense,
};

// Thin 3px bar. value is a percentage; the fill is clamped to 0-100.
const ProgressBar = ({ value, tone = 'neutral', style }) => {
  const pct = Math.min(Math.max(Number(value) || 0, 0), 100);
  return (
    <View
      style={[styles.track, style]}
      accessibilityRole="progressbar"
      accessibilityValue={{ min: 0, max: 100, now: Math.round(pct) }}
    >
      <View
        style={[
          styles.fill,
          { width: `${pct}%`, backgroundColor: TONES[tone] },
        ]}
      />
    </View>
  );
};

const styles = StyleSheet.create({
  track: {
    height: 3,
    borderRadius: radii.full,
    backgroundColor: colors.surfaceHigh,
    overflow: 'hidden',
  },
  fill: { height: '100%', borderRadius: radii.full },
});

export default ProgressBar;
