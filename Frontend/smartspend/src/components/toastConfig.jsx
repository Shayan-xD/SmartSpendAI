import React from 'react';
import { StyleSheet } from 'react-native';
import { BaseToast } from 'react-native-toast-message';
import { colors, fonts, radii, spacing } from '../theme';

// Toasts on the raised surface with a hairline border and a thin coloured edge.
// Same layout as BaseToast; only colours, borders and fonts change.
const makeToast = edgeColor => props =>
  (
    <BaseToast
      {...props}
      style={[styles.toast, { borderLeftColor: edgeColor }]}
      contentContainerStyle={styles.content}
      text1Style={styles.text1}
      text2Style={styles.text2}
      text2NumberOfLines={2}
    />
  );

const toastConfig = {
  success: makeToast(colors.income),
  error: makeToast(colors.danger),
  info: makeToast(colors.textMuted),
};

const styles = StyleSheet.create({
  toast: {
    backgroundColor: colors.surface,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.hairline,
    borderLeftWidth: 3,
    borderRadius: radii.md,
    elevation: 0,
    shadowOpacity: 0,
  },
  content: { paddingHorizontal: spacing.md },
  text1: { fontFamily: fonts.medium, fontSize: 14, color: colors.text },
  text2: {
    fontFamily: fonts.regular,
    fontSize: 13,
    color: colors.textSecondary,
  },
});

export default toastConfig;
