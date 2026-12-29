import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { colors, radii, spacing, type } from '../../theme';

export const Swatch = ({ color }) => (
  <View style={[styles.swatch, { backgroundColor: color }]} />
);

// Row of colour keys, each with the figure for whatever is selected in the chart.
// items: [{ label, value, color }]
const Legend = ({ items }) => (
  <View style={styles.row}>
    {items.map(item => (
      <View key={item.label} style={styles.item} accessible>
        <View style={styles.label}>
          <Swatch color={item.color} />
          <Text style={styles.name} numberOfLines={1}>
            {item.label}
          </Text>
        </View>
        <Text style={styles.value} numberOfLines={1} adjustsFontSizeToFit>
          {item.value}
        </Text>
      </View>
    ))}
  </View>
);

const styles = StyleSheet.create({
  row: { flexDirection: 'row', gap: spacing.md, marginBottom: spacing.md },
  item: { flex: 1, gap: spacing.xxs },
  label: { flexDirection: 'row', alignItems: 'center', gap: spacing.xs },
  swatch: { width: 10, height: 10, borderRadius: radii.full },
  name: { ...type.small, color: colors.textSecondary, flexShrink: 1 },
  value: { ...type.amountLg, color: colors.text },
});

export default Legend;
