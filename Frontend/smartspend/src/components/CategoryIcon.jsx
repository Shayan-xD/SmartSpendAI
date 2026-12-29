import React from 'react';
import { View, StyleSheet } from 'react-native';
import Icon from './icons/Icon';
import { colors, layout, radii } from '../theme';

const CATEGORY_ICONS = [
  'food',
  'fuel',
  'entertainment',
  'bills',
  'shopping',
  'healthcare',
  'travel',
  'income',
];

// Category line glyph in a hairline circle. One neutral colour for every category,
// so amounts carry the colour, not the icons. Unknown categories get a wallet.
const CategoryIcon = ({ category, size = layout.rowIcon }) => {
  const key = category?.toLowerCase();
  const name = CATEGORY_ICONS.includes(key) ? key : 'wallet';

  return (
    <View
      style={[styles.circle, { width: size, height: size }]}
      accessibilityElementsHidden
      importantForAccessibility="no-hide-descendants"
    >
      <Icon name={name} size={Math.round(size * 0.5)} color={colors.text} />
    </View>
  );
};

const styles = StyleSheet.create({
  circle: {
    borderRadius: radii.full,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.hairline,
    alignItems: 'center',
    justifyContent: 'center',
  },
});

export default CategoryIcon;
