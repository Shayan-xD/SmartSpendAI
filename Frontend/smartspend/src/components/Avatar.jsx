import React from 'react';
import { StyleSheet, Text } from 'react-native';
import PressableScale from './PressableScale';
import { borders, colors, layout, radii, type } from '../theme';

const initialsOf = name =>
  (name || '')
    .trim()
    .split(/\s+/)
    .filter((_, index, words) => index === 0 || index === words.length - 1)
    .map(word => word[0]?.toUpperCase() ?? '')
    .join('') || '?';

// The user's initials in a circle. With onPress it is a button.
// size: 'md' | 'lg'.
const Avatar = ({ name, size = 'md', onPress, accessibilityLabel }) => {
  const large = size === 'lg';
  return (
    <PressableScale
      onPress={onPress}
      disabled={!onPress}
      accessible={!!onPress}
      accessibilityLabel={accessibilityLabel}
      style={[styles.circle, large && styles.large]}
    >
      <Text style={[styles.initials, large && styles.initialsLarge]}>
        {initialsOf(name)}
      </Text>
    </PressableScale>
  );
};

const styles = StyleSheet.create({
  circle: {
    width: layout.touch,
    height: layout.touch,
    borderRadius: radii.full,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: colors.surfaceHigh,
    borderWidth: borders.thin,
    borderColor: colors.accent,
  },
  large: { width: layout.avatar, height: layout.avatar },
  initials: { ...type.button, color: colors.accent, includeFontPadding: false },
  initialsLarge: { ...type.title },
});

export default Avatar;
