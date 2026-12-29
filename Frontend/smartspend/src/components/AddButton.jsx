import React from 'react';
import { TouchableOpacity, StyleSheet } from 'react-native';
import Icon from './icons/Icon';
import { colors, layout, spacing } from '../theme';

// Flat apricot "add" button, bottom right. Opens the assistant, which is how records are added.
// No shadow or glow. Scroll content ends with layout.listBottomInset so it never covers a row.
const AddButton = ({ onPress }) => (
  <TouchableOpacity
    style={styles.button}
    onPress={onPress}
    activeOpacity={0.85}
    accessibilityRole="button"
    accessibilityLabel="Add with the assistant"
  >
    <Icon name="plus" size={24} color={colors.onAccent} strokeWidth={2} />
  </TouchableOpacity>
);

const styles = StyleSheet.create({
  button: {
    position: 'absolute',
    right: layout.gutter,
    bottom: spacing.lg,
    width: layout.addButton,
    height: layout.addButton,
    borderRadius: layout.addButton / 2,
    backgroundColor: colors.accent,
    alignItems: 'center',
    justifyContent: 'center',
  },
});

export default AddButton;
