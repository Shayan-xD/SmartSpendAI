import React from 'react';
import { View, Text, StyleSheet } from 'react-native';
import Icon from './icons/Icon';
import { colors, spacing, type } from '../theme';

// Quiet, left-aligned: a muted line icon, a title and one line of help text.
const EmptyState = ({ icon = 'receipt', title, message, style }) => (
  <View style={[styles.wrap, style]}>
    <Icon name={icon} size={28} color={colors.textMuted} />
    <Text style={styles.title}>{title}</Text>
    {!!message && <Text style={styles.message}>{message}</Text>}
  </View>
);

const styles = StyleSheet.create({
  wrap: { paddingVertical: spacing.xxl },
  title: { ...type.heading, color: colors.text, marginTop: spacing.md },
  message: {
    ...type.small,
    color: colors.textMuted,
    marginTop: spacing.xxs,
    maxWidth: 280,
  },
});

export default EmptyState;
