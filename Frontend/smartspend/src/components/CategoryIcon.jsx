import React from 'react';
import { View, StyleSheet } from 'react-native';
import Icon from './icons/Icon';
import { colors, icons, layout, radii } from '../theme';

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

// Category line glyph in a filled circle. One neutral colour for every category,
// so amounts carry the colour, not the icons. Unknown categories get a wallet.
const CategoryIcon = ({ category }) => {
  const key = category?.toLowerCase();
  const name = CATEGORY_ICONS.includes(key) ? key : 'wallet';

  return (
    <View
      style={styles.circle}
      accessibilityElementsHidden
      importantForAccessibility="no-hide-descendants"
    >
      <Icon name={name} size={icons.md} color={colors.text} />
    </View>
  );
};

const styles = StyleSheet.create({
  circle: {
    width: layout.rowIcon,
    height: layout.rowIcon,
    borderRadius: radii.full,
    backgroundColor: colors.surfaceHigh,
    alignItems: 'center',
    justifyContent: 'center',
  },
});

export default CategoryIcon;
