import React from 'react';
import { StyleSheet } from 'react-native';
import Icon from './icons/Icon';
import PressableScale from './PressableScale';
import Spinner from './Spinner';
import { colors, icons, layout, radii } from '../theme';

// Round icon-only button with a 44pt touch target. label is read by screen readers.
// variant: 'ghost' (back, close) | 'primary' (send).
const IconButton = ({
  icon,
  label,
  onPress,
  variant = 'ghost',
  disabled = false,
  loading = false,
  style,
}) => {
  const primary = variant === 'primary';
  const idle = primary ? colors.onAccent : colors.text;
  const color = disabled ? colors.textMuted : idle;
  return (
    <PressableScale
      onPress={onPress}
      disabled={disabled || loading}
      accessibilityLabel={label}
      accessibilityState={{ disabled: disabled || loading, busy: loading }}
      style={[
        styles.base,
        primary && styles.primary,
        primary && disabled && styles.disabled,
        style,
      ]}
    >
      {loading ? (
        <Spinner color={color} />
      ) : (
        <Icon name={icon} size={icons.md} color={color} />
      )}
    </PressableScale>
  );
};

const styles = StyleSheet.create({
  base: {
    width: layout.touch,
    height: layout.touch,
    borderRadius: radii.full,
    alignItems: 'center',
    justifyContent: 'center',
  },
  primary: { backgroundColor: colors.accent },
  disabled: { backgroundColor: colors.surfaceHigh },
});

export default IconButton;
