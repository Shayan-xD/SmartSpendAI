import React from 'react';
import { StyleSheet, Text } from 'react-native';
import Icon from './icons/Icon';
import PressableScale from './PressableScale';
import Spinner from './Spinner';
import { borders, colors, icons, layout, radii, spacing, type } from '../theme';

const FOREGROUND = {
  primary: colors.onAccent,
  secondary: colors.text,
  ghost: colors.textSecondary,
};

// The only text button in the app.
// variant: 'primary' | 'secondary' | 'ghost'. size: 'md' | 'sm'.
// icon and iconAfter are icon names. loading shows a spinner and blocks presses.
const Button = ({
  title,
  onPress,
  variant = 'primary',
  size = 'md',
  icon,
  iconAfter,
  loading = false,
  disabled = false,
  accessibilityLabel,
  style,
}) => {
  const small = size === 'sm';
  const color = disabled ? colors.textMuted : FOREGROUND[variant];
  const iconSize = small ? icons.sm : icons.md;

  return (
    <PressableScale
      onPress={onPress}
      disabled={disabled || loading}
      hitSlop={small ? spacing.xxs : undefined}
      accessibilityLabel={accessibilityLabel ?? title}
      accessibilityState={{ disabled: disabled || loading, busy: loading }}
      style={[
        styles.base,
        small && styles.small,
        styles[variant],
        disabled && variant !== 'ghost' && styles.disabled,
        style,
      ]}
    >
      {loading ? (
        <Spinner color={color} />
      ) : (
        <>
          {!!icon && <Icon name={icon} size={iconSize} color={color} />}
          <Text style={[styles.label, { color }]} numberOfLines={1}>
            {title}
          </Text>
          {!!iconAfter && (
            <Icon name={iconAfter} size={iconSize} color={color} />
          )}
        </>
      )}
    </PressableScale>
  );
};

const styles = StyleSheet.create({
  base: {
    minHeight: layout.control,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: spacing.xs,
    paddingHorizontal: spacing.lg,
    borderRadius: radii.md,
  },
  small: { minHeight: layout.controlSm, paddingHorizontal: spacing.md },
  primary: { backgroundColor: colors.accent },
  secondary: {
    backgroundColor: colors.surfaceHigh,
    borderWidth: borders.thin,
    borderColor: colors.outline,
  },
  // Text-only: no side padding, so it lines up with the content around it.
  ghost: { paddingHorizontal: 0 },
  disabled: {
    backgroundColor: colors.surfaceHigh,
    borderColor: colors.hairline,
  },
  label: { ...type.button, includeFontPadding: false },
});

export default Button;
