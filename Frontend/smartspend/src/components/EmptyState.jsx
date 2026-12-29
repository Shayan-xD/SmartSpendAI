import React from 'react';
import { View, Text, StyleSheet } from 'react-native';
import Button from './Button';
import Icon from './icons/Icon';
import { colors, icons, layout, spacing, type } from '../theme';

// Left-aligned icon, title and one line of help, for empty lists and failed loads.
// tone 'danger' marks an error. actionLabel and onAction add a button.
const EmptyState = ({
  icon = 'receipt',
  title,
  message,
  tone = 'neutral',
  actionLabel,
  onAction,
  busy = false,
}) => (
  <View style={styles.wrap}>
    <Icon
      name={icon}
      size={icons.lg}
      color={tone === 'danger' ? colors.danger : colors.textMuted}
    />
    <Text style={styles.title}>{title}</Text>
    {!!message && <Text style={styles.message}>{message}</Text>}
    {!!onAction && (
      <Button
        title={actionLabel}
        onPress={onAction}
        loading={busy}
        variant="secondary"
        size="sm"
        style={styles.action}
      />
    )}
  </View>
);

const styles = StyleSheet.create({
  wrap: { paddingVertical: spacing.lg },
  title: { ...type.heading, color: colors.text, marginTop: spacing.sm },
  message: {
    ...type.body,
    color: colors.textSecondary,
    marginTop: spacing.xxs,
    maxWidth: layout.measure,
  },
  action: { alignSelf: 'flex-start', marginTop: spacing.md },
});

export default EmptyState;
