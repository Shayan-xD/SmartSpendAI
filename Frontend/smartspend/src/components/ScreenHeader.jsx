import React from 'react';
import { View, Text, StyleSheet } from 'react-native';
import IconButton from './IconButton';
import { colors, layout, spacing, type } from '../theme';

// Page title with an optional line under it, an optional back button
// and an optional right-hand action. compact is for screens opened on top of the tabs.
const ScreenHeader = ({ title, subtitle, onBack, right, compact = false }) => (
  <View style={[styles.header, compact && styles.compact]}>
    {onBack && (
      <IconButton
        icon="back"
        label="Go back"
        onPress={onBack}
        style={styles.back}
      />
    )}
    <View style={styles.titleBlock}>
      <Text
        style={[styles.title, compact && styles.titleCompact]}
        accessibilityRole="header"
      >
        {title}
      </Text>
      {!!subtitle && <Text style={styles.subtitle}>{subtitle}</Text>}
    </View>
    {right}
  </View>
);

const styles = StyleSheet.create({
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.xs,
    paddingHorizontal: layout.gutter,
    paddingTop: spacing.lg,
    paddingBottom: spacing.lg,
  },
  compact: { paddingTop: spacing.xs, paddingBottom: spacing.sm },
  back: { marginLeft: -spacing.sm }, // the arrow, not its touch area, meets the gutter
  titleBlock: { flex: 1 },
  title: { ...type.title, color: colors.text },
  titleCompact: { ...type.heading },
  subtitle: { ...type.small, color: colors.textSecondary },
});

export default ScreenHeader;
