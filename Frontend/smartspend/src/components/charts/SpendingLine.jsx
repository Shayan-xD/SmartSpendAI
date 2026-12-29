import React, { useState } from 'react';
import { Animated, StyleSheet, Text, View } from 'react-native';
import Svg, { Circle, Line, Path } from 'react-native-svg';
import Legend from './Legend';
import { niceTicks } from './scale';
import useDrawIn from '../../hooks/useDrawIn';
import { borders, colors, spacing, type } from '../../theme';
import {
  formatCompact,
  formatMoney,
  monthName,
  parseLocalDate,
} from '../../utils/format';

const AnimatedPath = Animated.createAnimatedComponent(Path);
const AnimatedCircle = Animated.createAnimatedComponent(Circle);

const PLOT_HEIGHT = 148;
const AXIS_WIDTH = 40;
const TOP_SPACE = 8;
const LABEL_HEIGHT = 24;
const HEIGHT = TOP_SPACE + PLOT_HEIGHT + LABEL_HEIGHT;
const EDGE = 6; // room for the end dot

const daysIn = (year, month) => new Date(year, month, 0).getDate();

/** Running total for each day from 1 to days. */
const runningTotals = (daily, days) => {
  const byDay = new Map(
    daily.map(d => [parseLocalDate(d.date)?.getDate(), Number(d.amount)]),
  );
  let sum = 0;
  return Array.from({ length: days }, (_, index) => {
    sum += byDay.get(index + 1) || 0;
    return sum;
  });
};

const toPath = points =>
  points.map(([x, y], index) => `${index ? 'L' : 'M'}${x} ${y}`).join('');

const lengthOf = points =>
  points.reduce(
    (sum, [x, y], index) =>
      index
        ? sum + Math.hypot(x - points[index - 1][0], y - points[index - 1][1])
        : 0,
    0,
  );

// How this month's spending adds up day by day, against last month's line.
// Touching or dragging picks a day; the legend shows both totals for it.
const SpendingLine = ({ insights, play }) => {
  const [width, setWidth] = useState(0);
  const [picked, setPicked] = useState(null);
  const progress = useDrawIn(play && width > 0);

  const { currentMonth, previousMonth } = insights;
  const today = parseLocalDate(insights.today).getDate();
  const current = runningTotals(insights.dailySpending, today);
  const previous = runningTotals(
    insights.previousDailySpending,
    daysIn(previousMonth.year, previousMonth.month),
  );
  const days = Math.max(
    daysIn(currentMonth.year, currentMonth.month),
    previous.length,
  );

  const day = Math.min(picked ?? today, today);
  const ticks = niceTicks(
    Math.max(current[current.length - 1], previous[previous.length - 1]),
  );
  const top = ticks[ticks.length - 1];

  const plotWidth = Math.max(width - AXIS_WIDTH - EDGE, 1);
  const xOf = d => AXIS_WIDTH + ((d - 1) / (days - 1)) * plotWidth;
  const yOf = value => TOP_SPACE + PLOT_HEIGHT * (1 - value / top);
  const points = current.map((value, index) => [xOf(index + 1), yOf(value)]);
  const previousPoints = previous.map((value, index) => [
    xOf(index + 1),
    yOf(value),
  ]);

  const line = toPath(points);
  const length = Math.max(lengthOf(points), 1);
  const base = yOf(0);
  const area = `${line}L${xOf(today)} ${base}L${xOf(1)} ${base}Z`;

  const pick = event => {
    const x = event.nativeEvent.locationX - AXIS_WIDTH;
    const next = Math.round((x / plotWidth) * (days - 1)) + 1;
    setPicked(Math.min(Math.max(next, 1), today));
  };

  const currentName = monthName(currentMonth.month);
  const previousName = monthName(previousMonth.month);
  const previousDay = Math.min(day, previous.length);

  return (
    <View>
      <Legend
        items={[
          {
            label: `By ${day} ${currentName}`,
            value: formatMoney(current[day - 1]),
            color: colors.accent,
          },
          {
            label: `By ${previousDay} ${previousName}`,
            value: formatMoney(previous[previousDay - 1]),
            color: colors.outline,
          },
        ]}
      />

      <View
        style={styles.plot}
        onLayout={event => setWidth(event.nativeEvent.layout.width)}
        onStartShouldSetResponder={() => true}
        onMoveShouldSetResponder={() => true}
        onResponderGrant={pick}
        onResponderMove={pick}
        accessible
        accessibilityRole="image"
        accessibilityLabel={`Spent ${formatMoney(
          current[today - 1],
        )} by ${today} ${currentName}, compared with ${formatMoney(
          previous[Math.min(today, previous.length) - 1],
        )} at the same point in ${previousName}`}
      >
        {width > 0 && (
          <View pointerEvents="none">
            <Svg width={width} height={HEIGHT}>
              {ticks.map(tick => (
                <Line
                  key={tick}
                  x1={AXIS_WIDTH}
                  x2={width}
                  y1={yOf(tick)}
                  y2={yOf(tick)}
                  stroke={colors.hairline}
                  strokeWidth={borders.hairline}
                />
              ))}
              <Path
                d={toPath(previousPoints)}
                fill="none"
                stroke={colors.outline}
                strokeWidth={1.5}
                strokeLinejoin="round"
              />
              <AnimatedPath
                d={area}
                fill={colors.accent}
                fillOpacity={progress.interpolate({
                  inputRange: [0, 0.5, 1],
                  outputRange: [0, 0, 0.1],
                })}
              />
              <AnimatedPath
                d={line}
                fill="none"
                stroke={colors.accent}
                strokeWidth={2}
                strokeLinejoin="round"
                strokeLinecap="round"
                strokeDasharray={[length, length]}
                strokeDashoffset={progress.interpolate({
                  inputRange: [0, 1],
                  outputRange: [length, 0],
                })}
              />
              {picked !== null && (
                <Line
                  x1={xOf(day)}
                  x2={xOf(day)}
                  y1={TOP_SPACE}
                  y2={base}
                  stroke={colors.textMuted}
                  strokeWidth={1}
                />
              )}
              <AnimatedCircle
                cx={xOf(day)}
                cy={yOf(current[day - 1])}
                r={5}
                fill={colors.accent}
                stroke={colors.surface}
                strokeWidth={2}
                opacity={progress.interpolate({
                  inputRange: [0, 0.85, 1],
                  outputRange: [0, 0, 1],
                })}
              />
            </Svg>
            {ticks.map(tick => (
              <Text
                key={tick}
                style={[styles.tick, { top: yOf(tick) - TICK_CENTER }]}
              >
                {formatCompact(tick)}
              </Text>
            ))}
            {[1, 10, 20, days].map(d => (
              <Text
                key={d}
                style={[styles.day, { left: xOf(d) - DAY_WIDTH / 2 }]}
              >
                {d}
              </Text>
            ))}
          </View>
        )}
      </View>
    </View>
  );
};

const TICK_CENTER = type.caption.lineHeight / 2;
const DAY_WIDTH = 28;

const styles = StyleSheet.create({
  plot: { height: HEIGHT },
  tick: {
    ...type.caption,
    fontVariant: ['tabular-nums'],
    color: colors.textMuted,
    position: 'absolute',
    left: 0,
  },
  day: {
    ...type.caption,
    color: colors.textMuted,
    position: 'absolute',
    top: TOP_SPACE + PLOT_HEIGHT + spacing.xs,
    width: DAY_WIDTH,
    textAlign: 'center',
  },
});

export default SpendingLine;
