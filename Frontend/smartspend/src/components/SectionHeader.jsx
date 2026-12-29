import React from 'react';
import { View, Text, StyleSheet } from 'react-native';
import { colors, spacing, type } from '../theme';

// Small uppercase label on the left, optional quiet text or node on the right. No box.
const SectionHeader = ({ title, right, style }) => (
  <View style={[styles.row, style]}>
    <Text style={styles.title} accessibilityRole="header">
      {title}
    </Text>
    {typeof right === 'string' ? (
      <Text style={styles.right}>{right}</Text>
    ) : (
      right
    )}
  </View>
);

const styles = StyleSheet.create({
  row: {
    flexDirection: 'row',
    alignItems: 'baseline',
    justifyContent: 'space-between',
    marginBottom: spacing.xs,
  },
  title: { ...type.label, color: colors.textMuted },
  right: { ...type.label, color: colors.textSecondary },
});

export default SectionHeader;
