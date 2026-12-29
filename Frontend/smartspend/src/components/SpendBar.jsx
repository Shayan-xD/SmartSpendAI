import React from 'react';
import { View, Text, StyleSheet } from 'react-native';
import Amount from './Amount';
import ProgressBar from './ProgressBar';
import { colors, spacing, type } from '../theme';
import { formatMoney } from '../utils/format';

// Row inside a Card: label and amount on a line, the bar below.
// share is this item's share of the largest item (0-100), so the top item fills the width.
const SpendBar = ({ label, amount, share, decimals }) => (
  <View
    style={styles.wrap}
    accessible
    accessibilityLabel={`${label}, ${formatMoney(amount)}`}
  >
    <View style={styles.line}>
      <Text style={styles.label} numberOfLines={1}>
        {label}
      </Text>
      <Amount value={amount} decimals={decimals} />
    </View>
    <ProgressBar value={share} />
  </View>
);

const styles = StyleSheet.create({
  wrap: { paddingVertical: spacing.sm, gap: spacing.xs },
  line: { flexDirection: 'row', alignItems: 'baseline', gap: spacing.md },
  label: { ...type.bodyStrong, color: colors.text, flex: 1 },
});

export default SpendBar;
