import React, { useState } from 'react';
import { View, StyleSheet } from 'react-native';
import Chip from './Chip';
import PickerSheet from './PickerSheet';
import { layout, spacing } from '../theme';

// Row of filter chips. Each one opens a bottom sheet with its options.
// A chip shows the filter's name until a value other than the first ("All") is chosen.
// filters: [{ key, label, value, options, onChange }]
const FilterBar = ({ filters, style }) => {
  const [openKey, setOpenKey] = useState(null);

  return (
    <View style={[styles.bar, style]}>
      {filters.map(filter => {
        const active = filter.value !== filter.options[0];
        return (
          <React.Fragment key={filter.key}>
            <Chip
              label={active ? filter.value : `${filter.label}: ${filter.value}`}
              active={active}
              onPress={() => setOpenKey(filter.key)}
              accessibilityLabel={`${filter.label}: ${filter.value}. Change`}
            />
            <PickerSheet
              visible={openKey === filter.key}
              title={filter.label}
              options={filter.options}
              selected={filter.value}
              onSelect={filter.onChange}
              onClose={() => setOpenKey(null)}
            />
          </React.Fragment>
        );
      })}
    </View>
  );
};

const styles = StyleSheet.create({
  bar: {
    flexDirection: 'row',
    gap: spacing.xs,
    marginHorizontal: layout.gutter,
    marginBottom: spacing.lg,
  },
});

export default FilterBar;
