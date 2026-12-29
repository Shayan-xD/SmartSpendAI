import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import Amount from './Amount';
import Divider from './Divider';
import ProgressBar from './ProgressBar';
import { colors, spacing, type } from '../theme';
import { formatMoney } from '../utils/format';

// Row inside a Card for an amount measured against a limit or target.
// value of total on the left, aside ("Rs. 500 left") on the right, bar underneath.
const MeterRow = ({
  title,
  badge,
  value,
  total,
  aside,
  over = false,
  pct,
  tone,
  footer,
  divider,
  accessibilityLabel,
}) => (
  <View>
    {divider && <Divider />}
    <View style={styles.row} accessible accessibilityLabel={accessibilityLabel}>
      <View style={styles.top}>
        <Text style={styles.title} numberOfLines={2}>
          {title}
        </Text>
        {badge}
      </View>
      <ProgressBar value={pct} tone={tone} />
      <View style={styles.amounts}>
        <Text style={styles.of}>
          <Amount value={value} tone={over ? 'expense' : 'default'} />
          {` of ${formatMoney(total)}`}
        </Text>
        {!!aside && (
          <Text style={[styles.aside, over && styles.over]}>{aside}</Text>
        )}
      </View>
      {!!footer && <Text style={styles.footer}>{footer}</Text>}
    </View>
  </View>
);

const styles = StyleSheet.create({
  row: { paddingVertical: spacing.md, gap: spacing.sm },
  top: { flexDirection: 'row', gap: spacing.sm },
  title: { ...type.bodyStrong, color: colors.text, flex: 1 },
  amounts: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    alignItems: 'baseline',
    columnGap: spacing.md,
  },
  of: { ...type.amountSm, color: colors.textMuted },
  aside: { ...type.amountSm, color: colors.textSecondary },
  over: { color: colors.danger },
  footer: { ...type.small, color: colors.textMuted },
});

export default MeterRow;
