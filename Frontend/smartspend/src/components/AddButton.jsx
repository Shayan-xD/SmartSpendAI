import React from 'react';
import { StyleSheet } from 'react-native';
import Button from './Button';
import { elevation, layout, radii, spacing } from '../theme';

// Floating "Add", bottom right on every tab. Opens the assistant, which is how
// records are added. Scroll content ends with layout.listBottomInset to clear it.
const AddButton = ({ onPress }) => (
  <Button
    title="Add"
    icon="plus"
    onPress={onPress}
    accessibilityLabel="Add with the assistant"
    style={styles.button}
  />
);

const styles = StyleSheet.create({
  button: {
    position: 'absolute',
    right: layout.gutter,
    bottom: spacing.md,
    borderRadius: radii.full,
    ...elevation.floating,
  },
});

export default AddButton;
