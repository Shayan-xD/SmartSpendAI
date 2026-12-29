import React from 'react';
import {
  Text,
  TouchableOpacity,
  ActivityIndicator,
  StyleSheet,
} from 'react-native';
import { colors, fonts, radii, spacing } from '../theme';

// Flat apricot button with ink text. No gradient, no shadow. Shows a spinner while loading.
const PrimaryButton = ({
  title,
  onPress,
  loading = false,
  disabled = false,
  style,
}) => {
  const inactive = loading || disabled;
  return (
    <TouchableOpacity
      onPress={onPress}
      disabled={inactive}
      activeOpacity={0.8}
      accessibilityRole="button"
      accessibilityState={{ disabled: inactive, busy: loading }}
      style={[styles.button, inactive && styles.inactive, style]}
    >
      {loading ? (
        <ActivityIndicator color={colors.onAccent} />
      ) : (
        <Text style={styles.label}>{title}</Text>
      )}
    </TouchableOpacity>
  );
};

const styles = StyleSheet.create({
  button: {
    height: 52,
    borderRadius: radii.md,
    backgroundColor: colors.accent,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: spacing.lg,
  },
  inactive: { opacity: 0.55 },
  label: {
    fontFamily: fonts.semibold,
    fontSize: 16,
    letterSpacing: 0.2,
    color: colors.onAccent,
  },
});

export default PrimaryButton;
