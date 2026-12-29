import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { colors, radii, spacing, type } from '../theme';

const TONES = {
  neutral: { color: colors.textSecondary, backgroundColor: colors.surfaceHigh },
  success: { color: colors.success, backgroundColor: colors.successSoft },
  warning: { color: colors.warning, backgroundColor: colors.warningSoft },
  danger: { color: colors.danger, backgroundColor: colors.dangerSoft },
};

// Status tag. It always carries a word, so meaning never depends on colour alone.
const Badge = ({ label, tone = 'neutral', style }) => {
  const { color, backgroundColor } = TONES[tone];
  return (
    <View style={[styles.badge, { backgroundColor }, style]}>
      <Text style={[styles.label, { color }]}>{label}</Text>
    </View>
  );
};

const styles = StyleSheet.create({
  badge: {
    alignSelf: 'center',
    paddingHorizontal: spacing.xs,
    paddingVertical: spacing.xxs,
    borderRadius: radii.sm,
  },
  label: { ...type.caption, fontVariant: ['tabular-nums'] },
});

export default Badge;
