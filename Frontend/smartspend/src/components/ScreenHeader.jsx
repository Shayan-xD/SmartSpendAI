import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet } from 'react-native';
import Icon from './icons/Icon';
import { colors, layout, spacing, type } from '../theme';

// Left-aligned page title with an optional small eyebrow above it,
// an optional back button and an optional right-hand action.
const ScreenHeader = ({ eyebrow, title, onBack, right, style }) => (
  <View style={[styles.header, style]}>
    {onBack && (
      <TouchableOpacity
        onPress={onBack}
        style={styles.back}
        accessibilityRole="button"
        accessibilityLabel="Go back"
        hitSlop={spacing.xs}
      >
        <Icon name="back" size={22} color={colors.text} />
      </TouchableOpacity>
    )}
    <View style={styles.titleRow}>
      <View style={styles.titleBlock}>
        {!!eyebrow && <Text style={styles.eyebrow}>{eyebrow}</Text>}
        <Text style={styles.title} accessibilityRole="header">
          {title}
        </Text>
      </View>
      {right}
    </View>
  </View>
);

const styles = StyleSheet.create({
  header: {
    paddingHorizontal: layout.gutter,
    paddingTop: spacing.xl,
    paddingBottom: spacing.lg,
  },
  back: { alignSelf: 'flex-start', marginBottom: spacing.md },
  titleRow: { flexDirection: 'row', alignItems: 'flex-end' },
  titleBlock: { flex: 1 },
  eyebrow: { ...type.label, color: colors.textMuted, marginBottom: spacing.xs },
  title: { ...type.title, color: colors.text },
});

export default ScreenHeader;
