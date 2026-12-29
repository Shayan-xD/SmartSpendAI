import React from 'react';
import { StyleSheet, View } from 'react-native';
import Card from './Card';
import FadeIn from './FadeIn';
import { Block } from './Skeleton';
import { layout, radii, spacing, type } from '../theme';

// Still placeholder in the shape of the dashboard: balance, this month, a chart.
const DashboardSkeleton = () => (
  <FadeIn style={styles.wrap}>
    <View
      style={styles.group}
      accessible
      accessibilityRole="progressbar"
      accessibilityLabel="Loading"
    >
      <View style={styles.summary}>
        <Block width="30%" height={type.small.fontSize} />
        <Block width="65%" height={type.display.fontSize} />
      </View>
      <Card padded style={styles.columns}>
        {['income', 'spent'].map(key => (
          <View key={key} style={styles.column}>
            <Block width="40%" height={spacing.sm} />
            <Block width="80%" height={spacing.lg} />
          </View>
        ))}
      </Card>
      <Card padded>
        <Block width={184} height={184} style={styles.donut} />
        {['55%', '40%', '48%'].map(width => (
          <Block
            key={width}
            width={width}
            height={spacing.sm}
            style={styles.line}
          />
        ))}
      </Card>
    </View>
  </FadeIn>
);

const styles = StyleSheet.create({
  wrap: { paddingHorizontal: layout.gutter },
  group: { gap: spacing.lg },
  summary: { gap: spacing.sm },
  columns: { flexDirection: 'row' },
  column: { flex: 1, gap: spacing.sm },
  donut: {
    alignSelf: 'center',
    borderRadius: radii.full,
    marginBottom: spacing.md,
  },
  line: { marginVertical: spacing.sm },
});

export default DashboardSkeleton;
