import React from 'react';
import { Text, StyleSheet } from 'react-native';
import { colors, type } from '../theme';
import { formatMoney } from '../utils/format';

const SIZES = {
  display: type.display,
  lg: type.amountLg,
  md: type.amount,
};
const TONES = {
  default: colors.text,
  secondary: colors.textSecondary,
  muted: colors.textMuted,
  income: colors.income,
  expense: colors.expense,
};

// Money in Inter with tabular figures. sign: 'negative' | 'positive' adds -/+ before "Rs.".
const Amount = ({ value, size = 'md', tone = 'default', sign, style }) => (
  <Text
    style={[styles.base, SIZES[size], { color: TONES[tone] }, style]}
    numberOfLines={1}
    adjustsFontSizeToFit={size === 'display'}
  >
    {formatMoney(value, { sign })}
  </Text>
);

const styles = StyleSheet.create({
  base: { includeFontPadding: false },
});

export default Amount;
