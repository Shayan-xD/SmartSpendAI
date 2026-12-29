import React, { useState } from 'react';
import { View, Text, TouchableOpacity, StyleSheet } from 'react-native';
import Icon from './icons/Icon';
import PickerSheet from './PickerSheet';
import { colors, layout, spacing, type } from '../theme';

// Slim text bar of filters, e.g. "CATEGORY  All ⌄   PERIOD  This Month ⌄".
// Each filter opens a bottom sheet with its options.
// filters: [{ key, label, value, options, onChange }]
const FilterBar = ({ filters, style }) => {
  const [openKey, setOpenKey] = useState(null);
  const open = filters.find(f => f.key === openKey);

  return (
    <View style={[styles.bar, style]}>
      {filters.map(filter => (
        <TouchableOpacity
          key={filter.key}
          style={styles.item}
          onPress={() => setOpenKey(filter.key)}
          activeOpacity={0.6}
          accessibilityRole="button"
          accessibilityLabel={`${filter.label}: ${filter.value}. Change`}
        >
          <Text style={styles.label}>{filter.label}</Text>
          <Text style={styles.value} numberOfLines={1}>
            {filter.value}
          </Text>
          <Icon name="chevronDown" size={16} color={colors.textSecondary} />
        </TouchableOpacity>
      ))}

      <PickerSheet
        visible={!!open}
        title={open?.label ?? ''}
        options={open?.options ?? []}
        selected={open?.value}
        onSelect={value => open?.onChange(value)}
        onClose={() => setOpenKey(null)}
      />
    </View>
  );
};

const styles = StyleSheet.create({
  bar: {
    flexDirection: 'row',
    marginHorizontal: layout.gutter,
    borderTopWidth: StyleSheet.hairlineWidth,
    borderBottomWidth: StyleSheet.hairlineWidth,
    borderColor: colors.hairline,
  },
  item: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingVertical: spacing.sm,
    marginRight: spacing.lg,
    flexShrink: 1,
  },
  label: { ...type.label, color: colors.textMuted, marginRight: spacing.xs },
  value: {
    ...type.bodyStrong,
    color: colors.text,
    marginRight: spacing.xxs,
    flexShrink: 1,
  },
});

export default FilterBar;
