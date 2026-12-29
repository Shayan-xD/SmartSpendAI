import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import Icon from './icons/Icon';
import {
  borders,
  colors,
  elevation,
  icons,
  layout,
  radii,
  spacing,
  type,
} from '../theme';

const TOASTS = {
  success: { icon: 'check', color: colors.success },
  error: { icon: 'alert', color: colors.danger },
  info: { icon: 'info', color: colors.textSecondary },
};

const AppToast = ({ kind, text1, text2 }) => {
  const { icon, color } = TOASTS[kind];
  return (
    <View style={styles.wrap}>
      <View style={styles.toast} accessible accessibilityRole="alert">
        <Icon name={icon} size={icons.md} color={color} />
        <View style={styles.text}>
          <Text style={styles.text1} numberOfLines={3}>
            {text1}
          </Text>
          {!!text2 && (
            <Text style={styles.text2} numberOfLines={2}>
              {text2}
            </Text>
          )}
        </View>
      </View>
    </View>
  );
};

const toastConfig = {
  success: props => <AppToast {...props} kind="success" />,
  error: props => <AppToast {...props} kind="error" />,
  info: props => <AppToast {...props} kind="info" />,
};

const styles = StyleSheet.create({
  wrap: { width: '100%', paddingHorizontal: layout.gutter },
  toast: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.sm,
    minHeight: layout.control,
    paddingHorizontal: spacing.md,
    paddingVertical: spacing.sm,
    backgroundColor: colors.surfaceHigh,
    borderWidth: borders.hairline,
    borderColor: colors.hairline,
    borderRadius: radii.md,
    ...elevation.floating,
  },
  text: { flex: 1 },
  text1: { ...type.bodyStrong, color: colors.text },
  text2: { ...type.small, color: colors.textSecondary },
});

export default toastConfig;
