import React, { useState } from 'react';
import { Animated, Pressable, StyleSheet, Text, View } from 'react-native';
import Svg, { Circle, G } from 'react-native-svg';
import { Swatch } from './Legend';
import useDrawIn from '../../hooks/useDrawIn';
import { colors, layout, radii, spacing, type } from '../../theme';
import { formatMoney } from '../../utils/format';

const AnimatedCircle = Animated.createAnimatedComponent(Circle);

const SIZE = 184;
const THICKNESS = 22;
const RADIUS = (SIZE - THICKNESS) / 2;
const LENGTH = 2 * Math.PI * RADIUS;
const GAP = 3;
const MAX_SLICES = 6;

/** Largest categories first; whatever doesn't fit becomes "Other". */
const toSlices = categories => {
  const sorted = categories
    .map(c => ({
      name: c.category,
      amount: Number(c.totalAmount),
      color: colors.categories[c.category] || colors.categoryOther,
    }))
    .filter(c => c.amount > 0)
    .sort((a, b) => b.amount - a.amount);
  if (sorted.length <= MAX_SLICES) return sorted;

  const rest = sorted.slice(MAX_SLICES - 1);
  return [
    ...sorted.slice(0, MAX_SLICES - 1),
    {
      name: 'Other',
      amount: rest.reduce((sum, c) => sum + c.amount, 0),
      color: colors.categoryOther,
    },
  ];
};

const percent = share => (share < 0.01 ? '<1%' : `${Math.round(share * 100)}%`);

// Spending by category: a donut with the total in the middle and a legend that
// carries every name, share and amount. Tapping a row puts that category in the middle.
// The ring is uncovered clockwise when play turns true.
const CategoryDonut = ({ categories, play }) => {
  const [selected, setSelected] = useState(null);
  const progress = useDrawIn(play);

  const slices = toSlices(categories);
  const total = slices.reduce((sum, slice) => sum + slice.amount, 0);
  const active = slices.find(slice => slice.name === selected);
  const gap = slices.length > 1 ? GAP : 0;

  let start = 0;
  const arcs = slices.map(slice => {
    const length = (slice.amount / total) * LENGTH;
    const dash = Math.max(length - gap, 1);
    // A whole pattern (dash + space) minus the start, so the offset is never negative.
    const arc = { ...slice, dash, offset: dash + LENGTH - start };
    start += length;
    return arc;
  });

  return (
    <View>
      <View style={styles.chart}>
        <Svg width={SIZE} height={SIZE}>
          <G rotation={-90} origin={`${SIZE / 2}, ${SIZE / 2}`}>
            {arcs.map(arc => (
              <Circle
                key={arc.name}
                cx={SIZE / 2}
                cy={SIZE / 2}
                r={RADIUS}
                fill="none"
                stroke={arc.color}
                strokeWidth={THICKNESS}
                strokeDasharray={[arc.dash, LENGTH]}
                strokeDashoffset={arc.offset}
                opacity={active && active.name !== arc.name ? 0.3 : 1}
              />
            ))}
            {/* Card-coloured cover that slides off the ring */}
            <AnimatedCircle
              cx={SIZE / 2}
              cy={SIZE / 2}
              r={RADIUS}
              fill="none"
              stroke={colors.surface}
              strokeWidth={THICKNESS + 2}
              strokeDasharray={[LENGTH, LENGTH]}
              strokeDashoffset={progress.interpolate({
                inputRange: [0, 1],
                outputRange: [2 * LENGTH, LENGTH],
              })}
            />
          </G>
        </Svg>
        <View style={styles.center} pointerEvents="none">
          <Text style={styles.centerLabel} numberOfLines={1}>
            {active ? active.name : 'Spent'}
          </Text>
          <Text
            style={styles.centerValue}
            numberOfLines={1}
            adjustsFontSizeToFit
          >
            {formatMoney(Math.round(active ? active.amount : total))}
          </Text>
        </View>
      </View>

      {slices.map(slice => {
        const isActive = slice.name === selected;
        const share = percent(slice.amount / total);
        return (
          <Pressable
            key={slice.name}
            onPress={() => setSelected(isActive ? null : slice.name)}
            style={({ pressed }) => [
              styles.row,
              (pressed || isActive) && styles.rowActive,
            ]}
            accessibilityRole="button"
            accessibilityState={{ selected: isActive }}
            accessibilityLabel={`${slice.name}, ${formatMoney(
              slice.amount,
            )}, ${share} of spending`}
          >
            <Swatch color={slice.color} />
            <Text style={styles.name} numberOfLines={1}>
              {slice.name}
            </Text>
            <Text style={styles.share}>{share}</Text>
            <Text style={styles.amount} numberOfLines={1}>
              {formatMoney(slice.amount)}
            </Text>
          </Pressable>
        );
      })}
    </View>
  );
};

const styles = StyleSheet.create({
  chart: {
    alignSelf: 'center',
    marginTop: spacing.xs,
    marginBottom: spacing.md,
  },
  center: {
    ...StyleSheet.absoluteFill,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: THICKNESS + spacing.md,
  },
  centerLabel: { ...type.small, color: colors.textSecondary },
  centerValue: { ...type.amountLg, color: colors.text },
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.sm,
    minHeight: layout.touch,
    marginHorizontal: -spacing.xs,
    paddingHorizontal: spacing.xs,
    borderRadius: radii.sm,
  },
  rowActive: { backgroundColor: colors.surfaceHigh },
  name: { ...type.body, color: colors.text, flex: 1 },
  share: { ...type.amountSm, color: colors.textMuted },
  amount: {
    ...type.amount,
    color: colors.text,
    minWidth: 96,
    textAlign: 'right',
  },
});

export default CategoryDonut;
