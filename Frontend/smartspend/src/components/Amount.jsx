import React from 'react';
import { Text, StyleSheet } from 'react-native';
import { colors, type } from '../theme';
import { formatMoney } from '../utils/format';

const SIZES = {
  display: type.display,
  lg: type.amountLg,
  md: type.amount,
  sm: type.amountSm,
};
const TONES = {
  default: colors.text,
  secondary: colors.textSecondary,
  muted: colors.textMuted,
  income: colors.income,
  expense: colors.expense,
};

// Money in Inter with tabular figures. sign: 'negative' | 'positive' adds a sign before "Rs.".
// decimals forces two decimals, so a column with any fraction in it lines up.
const Amount = ({
  value,
  size = 'md',
  tone = 'default',
  sign,
  decimals,
  style,
}) => (
  <Text
    style={[styles.base, SIZES[size], { color: TONES[tone] }, style]}
    numberOfLines={1}
    adjustsFontSizeToFit={size === 'display' || size === 'lg'}
  >
    {formatMoney(value, { sign, decimals })}
  </Text>
);

const styles = StyleSheet.create({
  base: { includeFontPadding: false },
});

export default Amount;
