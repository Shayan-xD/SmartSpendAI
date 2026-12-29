import React, { useState } from 'react';
import { Animated, Pressable, StyleSheet, Text, View } from 'react-native';
import Legend from './Legend';
import { niceTicks } from './scale';
import useDrawIn from '../../hooks/useDrawIn';
import { borders, colors, radii, spacing, type } from '../../theme';
import { formatCompact, formatMoney, monthName } from '../../utils/format';

const PLOT_HEIGHT = 148;
const AXIS_WIDTH = 40;
const BAR_WIDTH = 13;

const Bar = ({ value, top, color, progress }) => (
  <Animated.View
    style={[
      styles.bar,
      {
        height: Math.max((value / top) * PLOT_HEIGHT, value > 0 ? 2 : 0),
        backgroundColor: color,
        transform: [{ scaleY: progress }],
      },
    ]}
  />
);

// Income and spending side by side for each month. Tapping a month shows its
// figures in the legend; the latest month is shown at first.
const IncomeExpenseBars = ({ history, play }) => {
  const [selected, setSelected] = useState(history.length - 1);
  const progress = useDrawIn(play, true);

  const months = history.map(m => ({
    label: monthName(m.month),
    name: `${monthName(m.month)} ${m.year}`,
    income: Number(m.income),
    expenses: Number(m.expenses),
  }));
  const active = months[Math.min(selected, months.length - 1)];
  const ticks = niceTicks(
    Math.max(...months.flatMap(m => [m.income, m.expenses])),
  );
  const top = ticks[ticks.length - 1];

  return (
    <View>
      <Legend
        items={[
          {
            label: `Income, ${active.label}`,
            value: formatMoney(active.income),
            color: colors.income,
          },
          {
            label: `Spent, ${active.label}`,
            value: formatMoney(active.expenses),
            color: colors.expense,
          },
        ]}
      />

      <View>
        <View style={styles.grid} pointerEvents="none">
          {ticks.map(tick => (
            <View
              key={tick}
              style={[styles.tick, { bottom: (tick / top) * PLOT_HEIGHT }]}
            >
              <Text style={styles.tickLabel}>{formatCompact(tick)}</Text>
              <View style={styles.gridLine} />
            </View>
          ))}
        </View>

        <View style={styles.months}>
          {months.map((month, index) => {
            const isActive = month === active;
            return (
              <Pressable
                key={month.name}
                onPress={() => setSelected(index)}
                style={styles.month}
                accessibilityRole="button"
                accessibilityState={{ selected: isActive }}
                accessibilityLabel={`${month.name}: income ${formatMoney(
                  month.income,
                )}, spent ${formatMoney(month.expenses)}`}
              >
                <View style={[styles.bars, !isActive && styles.quiet]}>
                  <Bar
                    value={month.income}
                    top={top}
                    color={colors.income}
                    progress={progress}
                  />
                  <Bar
                    value={month.expenses}
                    top={top}
                    color={colors.expense}
                    progress={progress}
                  />
                </View>
                <Text
                  style={[styles.monthLabel, isActive && styles.monthActive]}
                >
                  {month.label}
                </Text>
              </Pressable>
            );
          })}
        </View>
      </View>
    </View>
  );
};

const LABEL_HEIGHT = 28;
const TOP_SPACE = 8;

const styles = StyleSheet.create({
  grid: {
    position: 'absolute',
    left: 0,
    right: 0,
    bottom: LABEL_HEIGHT,
    height: PLOT_HEIGHT,
  },
  tick: {
    position: 'absolute',
    left: 0,
    right: 0,
    // Android hides text in a zero-height row, so the row is one line tall and
    // moved down by half, which puts its middle on the tick.
    height: type.caption.lineHeight,
    marginBottom: -type.caption.lineHeight / 2,
    flexDirection: 'row',
    alignItems: 'center',
  },
  tickLabel: {
    ...type.caption,
    fontVariant: ['tabular-nums'],
    color: colors.textMuted,
    width: AXIS_WIDTH,
  },
  gridLine: {
    flex: 1,
    height: borders.hairline,
    backgroundColor: colors.hairline,
  },
  months: { flexDirection: 'row', marginLeft: AXIS_WIDTH },
  month: { flex: 1, alignItems: 'center', paddingTop: TOP_SPACE },
  bars: {
    height: PLOT_HEIGHT,
    flexDirection: 'row',
    alignItems: 'flex-end',
    gap: 2,
  },
  quiet: { opacity: 0.55 },
  bar: {
    width: BAR_WIDTH,
    borderTopLeftRadius: radii.sm / 1.5,
    borderTopRightRadius: radii.sm / 1.5,
    transformOrigin: 'bottom',
  },
  monthLabel: {
    ...type.caption,
    color: colors.textMuted,
    height: LABEL_HEIGHT,
    paddingTop: spacing.xs,
  },
  monthActive: { color: colors.text },
});

export default IncomeExpenseBars;
