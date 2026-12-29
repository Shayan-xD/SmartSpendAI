import React from 'react';
import { View, Text, StyleSheet } from 'react-native';
import { colors, layout, spacing, type } from '../theme';

// Open list row: optional leading node, title + meta, trailing node.
// Rows after the first get a hairline divider that starts where the text starts.
const ListRow = ({
  leading,
  title,
  meta,
  trailing,
  divider = true,
  accessibilityLabel,
}) => (
  <View
    accessible={!!accessibilityLabel}
    accessibilityLabel={accessibilityLabel}
  >
    {divider && <View style={[styles.divider, leading && styles.inset]} />}
    <View style={styles.row}>
      {leading}
      <View style={[styles.text, leading && styles.textInset]}>
        <Text style={styles.title} numberOfLines={1}>
          {title}
        </Text>
        {!!meta && (
          <Text style={styles.meta} numberOfLines={1}>
            {meta}
          </Text>
        )}
      </View>
      {trailing}
    </View>
  </View>
);

const styles = StyleSheet.create({
  divider: {
    height: StyleSheet.hairlineWidth,
    backgroundColor: colors.hairline,
  },
  inset: { marginLeft: layout.rowIcon + spacing.md },
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingVertical: spacing.md,
  },
  text: { flex: 1, marginRight: spacing.md },
  textInset: { marginLeft: spacing.md },
  title: { ...type.bodyStrong, color: colors.text },
  meta: { ...type.small, color: colors.textMuted },
});

export default ListRow;
