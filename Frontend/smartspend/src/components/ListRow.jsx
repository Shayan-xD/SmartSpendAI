import React from 'react';
import { Pressable, View, Text, StyleSheet } from 'react-native';
import Divider from './Divider';
import { colors, layout, spacing, type } from '../theme';

// Row inside a Card: optional leading node, title and meta, trailing node.
// Rows after the first get a divider that starts where the text starts.
// With onPress the row highlights while it is held.
const ListRow = ({
  leading,
  leadingWidth = layout.rowIcon,
  title,
  meta,
  trailing,
  divider = true,
  selected = false,
  onPress,
  accessibilityLabel,
}) => {
  const content = (
    <>
      {leading}
      <View style={styles.text}>
        <Text
          style={[styles.title, selected && styles.selected]}
          numberOfLines={1}
        >
          {title}
        </Text>
        {!!meta && (
          <Text style={styles.meta} numberOfLines={1}>
            {meta}
          </Text>
        )}
      </View>
      {trailing}
    </>
  );

  return (
    <View>
      {divider && (
        <Divider style={leading && { marginLeft: leadingWidth + spacing.sm }} />
      )}
      {onPress ? (
        <Pressable
          onPress={onPress}
          style={({ pressed }) => [styles.row, pressed && styles.pressed]}
          accessibilityRole="button"
          accessibilityState={{ selected }}
          accessibilityLabel={accessibilityLabel}
        >
          {content}
        </Pressable>
      ) : (
        <View
          style={styles.row}
          accessible={!!accessibilityLabel}
          accessibilityLabel={accessibilityLabel}
        >
          {content}
        </View>
      )}
    </View>
  );
};

const styles = StyleSheet.create({
  // The negative margin lets the pressed highlight reach the card's edges.
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.sm,
    minHeight: layout.control,
    paddingVertical: spacing.sm,
    marginHorizontal: -spacing.md,
    paddingHorizontal: spacing.md,
  },
  pressed: { backgroundColor: colors.surfaceHigh },
  text: { flex: 1 },
  title: { ...type.bodyStrong, color: colors.text },
  selected: { color: colors.accent },
  meta: { ...type.small, color: colors.textMuted },
});

export default ListRow;
