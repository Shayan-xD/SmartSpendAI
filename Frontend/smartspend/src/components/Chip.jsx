import React from 'react';
import { StyleSheet, Text } from 'react-native';
import Icon from './icons/Icon';
import PressableScale from './PressableScale';
import { borders, colors, icons, layout, radii, spacing, type } from '../theme';

// Filter chip that opens a list of options. active marks a filter that is narrowing the list.
const Chip = ({ label, active = false, onPress, accessibilityLabel }) => (
  <PressableScale
    onPress={onPress}
    hitSlop={spacing.xxs}
    accessibilityLabel={accessibilityLabel ?? label}
    style={[styles.chip, active && styles.active]}
  >
    <Text
      style={[styles.label, active && styles.labelActive]}
      numberOfLines={1}
    >
      {label}
    </Text>
    <Icon
      name="chevronDown"
      size={icons.sm}
      color={active ? colors.accent : colors.textSecondary}
    />
  </PressableScale>
);

const styles = StyleSheet.create({
  chip: {
    minHeight: layout.controlSm,
    flexShrink: 1,
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.xxs,
    paddingLeft: spacing.md,
    paddingRight: spacing.sm,
    borderRadius: radii.full,
    borderWidth: borders.thin,
    borderColor: colors.hairline,
    backgroundColor: colors.surface,
  },
  active: { borderColor: colors.accent },
  label: { ...type.label, color: colors.textSecondary, flexShrink: 1 },
  labelActive: { color: colors.accent },
});

export default Chip;
