import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import Logo from './Logo';
import { colors, spacing, type } from '../theme';

// Mark and name side by side, as in Design/logo. size: 'md' | 'lg'.
const Wordmark = ({ size = 'md' }) => {
  const large = size === 'lg';
  return (
    <View
      style={styles.row}
      accessible
      accessibilityRole="image"
      accessibilityLabel="SmartSpend AI"
    >
      <Logo size={large ? 48 : 32} />
      <Text style={[styles.text, large && styles.large]}>
        SmartSpend <Text style={styles.ai}>AI</Text>
      </Text>
    </View>
  );
};

const styles = StyleSheet.create({
  row: { flexDirection: 'row', alignItems: 'center', gap: spacing.sm },
  text: { ...type.heading, color: colors.text },
  large: { ...type.title },
  ai: { color: colors.accent },
});

export default Wordmark;
