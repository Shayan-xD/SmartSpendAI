import React from 'react';
import { View, Text, StyleSheet } from 'react-native';
import ProgressBar from './ProgressBar';
import { colors, spacing, type } from '../theme';
import { formatMoney } from '../utils/format';

// One horizontal bar: label and amount on a line, the bar below.
// share is this item's share of the largest item (0-100), so the top item fills the width.
const SpendBar = ({ label, amount, share, meta, style }) => (
  <View
    style={[styles.wrap, style]}
    accessible
    accessibilityLabel={`${label}, ${formatMoney(amount)}`}
  >
    <View style={styles.line}>
      <Text style={styles.label} numberOfLines={1}>
        {label}
        {!!meta && <Text style={styles.meta}>{`  ${meta}`}</Text>}
      </Text>
      <Text style={styles.amount}>{formatMoney(amount)}</Text>
    </View>
    <ProgressBar value={share} tone="accent" style={styles.bar} />
  </View>
);

const styles = StyleSheet.create({
  wrap: { paddingVertical: spacing.sm },
  line: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'baseline',
  },
  label: {
    ...type.bodyStrong,
    color: colors.text,
    flex: 1,
    marginRight: spacing.md,
  },
  meta: { ...type.small, color: colors.textMuted },
  amount: { ...type.amount, color: colors.text },
  bar: { marginTop: spacing.xs },
});

export default SpendBar;
