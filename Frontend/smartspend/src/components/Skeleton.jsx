import React from 'react';
import { StyleSheet, View } from 'react-native';
import Card from './Card';
import Divider from './Divider';
import FadeIn from './FadeIn';
import { colors, layout, radii, spacing, type } from '../theme';

export const Block = ({ width, height, style }) => (
  <View style={[styles.block, { width, height }, style]} />
);

const ROWS = ['60%', '45%', '70%', '50%'];

// Still placeholder in the shape of a tab screen: a total (optional) and a card of rows.
const Skeleton = ({ summary = true }) => (
  <FadeIn style={styles.wrap}>
    <View
      accessible
      accessibilityRole="progressbar"
      accessibilityLabel="Loading"
    >
      {summary && (
        <View style={styles.summary}>
          <Block width="30%" height={type.small.fontSize} />
          <Block width="65%" height={type.display.fontSize} />
        </View>
      )}
      <Card>
        {ROWS.map((width, index) => (
          <View key={width}>
            {index > 0 && <Divider style={styles.inset} />}
            <View style={styles.row}>
              <Block
                width={layout.rowIcon}
                height={layout.rowIcon}
                style={styles.round}
              />
              <View style={styles.text}>
                <Block width={width} height={spacing.sm} />
              </View>
              <Block width={spacing.xxxl} height={spacing.sm} />
            </View>
          </View>
        ))}
      </Card>
    </View>
  </FadeIn>
);

const styles = StyleSheet.create({
  wrap: { paddingHorizontal: layout.gutter },
  summary: { gap: spacing.sm, marginBottom: spacing.lg },
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.sm,
    paddingVertical: spacing.sm,
  },
  text: { flex: 1 },
  inset: { marginLeft: layout.rowIcon + spacing.sm },
  block: { backgroundColor: colors.surfaceHigh, borderRadius: radii.sm },
  round: { borderRadius: radii.full },
});

export default Skeleton;
