import React from 'react';
import {
  Modal,
  View,
  Text,
  Pressable,
  ScrollView,
  StyleSheet,
} from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import FadeIn from './FadeIn';
import Icon from './icons/Icon';
import IconButton from './IconButton';
import ListRow from './ListRow';
import useReducedMotion from '../hooks/useReducedMotion';
import {
  borders,
  colors,
  icons,
  layout,
  motion,
  radii,
  spacing,
  type,
} from '../theme';

// Bottom sheet listing options as rows. The selected one is apricot with a check.
const PickerSheet = ({
  visible,
  title,
  options,
  selected,
  onSelect,
  onClose,
}) => {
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
        <FadeIn distance={motion.sheetRise} style={styles.sheet}>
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
          <ScrollView
            bounces={false}
            contentContainerStyle={[
              styles.options,
              { paddingBottom: insets.bottom + spacing.md },
            ]}
          >
            {options.map((option, index) => {
              const active = option === selected;
              return (
                <ListRow
                  key={option}
                  title={option}
                  divider={index > 0}
                  selected={active}
                  onPress={() => {
                    onSelect(option);
                    onClose();
                  }}
                  trailing={
                    active && (
                      <Icon
                        name="check"
                        size={icons.md}
                        color={colors.accent}
                      />
                    )
                  }
                />
              );
            })}
          </ScrollView>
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
  options: { paddingHorizontal: layout.gutter },
});

export default PickerSheet;
