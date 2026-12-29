import React from 'react';
import { StyleSheet, View } from 'react-native';
import { borders, colors, radii, spacing } from '../theme';

// Raised surface that groups related rows. Rows bring their own vertical padding,
// so padded adds it only for free-form content.
const Card = ({ children, padded = false, style }) => (
  <View style={[styles.card, padded && styles.padded, style]}>{children}</View>
);

const styles = StyleSheet.create({
  card: {
    backgroundColor: colors.surface,
    borderRadius: radii.lg,
    borderWidth: borders.hairline,
    borderColor: colors.hairline,
    paddingHorizontal: spacing.md,
    overflow: 'hidden',
  },
  padded: { paddingVertical: spacing.md },
});

export default Card;
