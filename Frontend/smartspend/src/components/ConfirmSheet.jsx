import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import Button from './Button';
import Sheet from './Sheet';
import { colors, layout, spacing, type } from '../theme';

// Asks before doing something. The confirm button repeats the action's name.
const ConfirmSheet = ({
  visible,
  title,
  message,
  confirmLabel,
  onConfirm,
  onClose,
}) => (
  <Sheet visible={visible} title={title} onClose={onClose}>
    <View style={styles.content}>
      <Text style={styles.message}>{message}</Text>
      <Button title={confirmLabel} onPress={onConfirm} />
      <Button title="Cancel" variant="secondary" onPress={onClose} />
    </View>
  </Sheet>
);

const styles = StyleSheet.create({
  content: { paddingHorizontal: layout.gutter, gap: spacing.sm },
  message: {
    ...type.body,
    color: colors.textSecondary,
    marginBottom: spacing.xs,
  },
});

export default ConfirmSheet;
