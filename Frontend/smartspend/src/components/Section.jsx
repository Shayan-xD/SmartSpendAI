import React from 'react';
import { View, Text, StyleSheet } from 'react-native';
import Button from './Button';
import Card from './Card';
import { colors, layout, spacing, type } from '../theme';

// A titled Card at the screen gutter. right is a short figure level with the title.
// action is a small text button there instead: { label, onPress }.
// quiet uses the smaller title, for repeated groups such as days.
const Section = ({ title, right, action, quiet = false, padded, children }) => (
  <View style={styles.section}>
    {!!title && (
      <View style={[styles.header, action && styles.headerAction]}>
        <Text
          style={quiet ? styles.titleQuiet : styles.title}
          accessibilityRole="header"
        >
          {title}
        </Text>
        {!!right && <Text style={styles.right}>{right}</Text>}
        {!!action && (
          <Button
            title={action.label}
            iconAfter="chevronRight"
            variant="ghost"
            size="sm"
            onPress={action.onPress}
          />
        )}
      </View>
    )}
    <Card padded={padded}>{children}</Card>
  </View>
);

const styles = StyleSheet.create({
  section: { paddingHorizontal: layout.gutter, marginBottom: spacing.lg },
  header: {
    flexDirection: 'row',
    alignItems: 'baseline',
    justifyContent: 'space-between',
    marginBottom: spacing.xs,
    // Level with the text and amounts inside the card below.
    paddingHorizontal: spacing.md,
  },
  headerAction: { alignItems: 'center', marginBottom: 0 },
  title: { ...type.heading, color: colors.text },
  titleQuiet: { ...type.label, color: colors.textSecondary },
  right: { ...type.amountSm, color: colors.textSecondary },
});

export default Section;
