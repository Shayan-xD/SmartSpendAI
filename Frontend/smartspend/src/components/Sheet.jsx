import React from 'react';
import { Modal, Pressable, StyleSheet, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import FadeIn from './FadeIn';
import IconButton from './IconButton';
import useReducedMotion from '../hooks/useReducedMotion';
import {
  borders,
  colors,
  layout,
  motion,
  radii,
  spacing,
  type,
} from '../theme';

// Bottom sheet with a title and a close button. Tapping outside closes it.
const Sheet = ({ visible, title, onClose, children }) => {
  const insets = useSafeAreaInsets();
  const reduced = useReducedMotion();

  return (
    <Modal
      visible={visible}
      transparent
      animationType={reduced ? 'none' : 'fade'}
      statusBarTranslucent
      navigationBarTranslucent
      onRequestClose={onClose}
    >
      <View style={styles.root}>
        <Pressable
          style={[StyleSheet.absoluteFill, styles.scrim]}
          onPress={onClose}
          accessibilityRole="button"
          accessibilityLabel="Close"
        />
        <FadeIn
          distance={motion.sheetRise}
          style={[styles.sheet, { paddingBottom: insets.bottom + spacing.md }]}
        >
          <View style={styles.header}>
            <Text style={styles.title} accessibilityRole="header">
              {title}
            </Text>
            <IconButton
              icon="close"
              label="Close"
              onPress={onClose}
              style={styles.close}
            />
          </View>
          {children}
        </FadeIn>
      </View>
    </Modal>
  );
};

const styles = StyleSheet.create({
  root: { flex: 1, justifyContent: 'flex-end' },
  scrim: { backgroundColor: colors.overlay },
  sheet: {
    maxHeight: '70%',
    backgroundColor: colors.surface,
    borderTopLeftRadius: radii.lg,
    borderTopRightRadius: radii.lg,
    borderTopWidth: borders.hairline,
    borderColor: colors.hairline,
    overflow: 'hidden',
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: layout.gutter,
    paddingVertical: spacing.xs,
  },
  title: { ...type.heading, color: colors.text },
  close: { marginRight: -spacing.sm },
});

export default Sheet;
