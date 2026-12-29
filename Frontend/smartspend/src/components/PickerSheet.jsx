import React from 'react';
import { ScrollView, StyleSheet } from 'react-native';
import Icon from './icons/Icon';
import ListRow from './ListRow';
import Sheet from './Sheet';
import { colors, icons, layout } from '../theme';

// Bottom sheet listing options as rows. The selected one is apricot with a check.
const PickerSheet = ({
  visible,
  title,
  options,
  selected,
  onSelect,
  onClose,
}) => (
  <Sheet visible={visible} title={title} onClose={onClose}>
    <ScrollView bounces={false} contentContainerStyle={styles.options}>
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
                <Icon name="check" size={icons.md} color={colors.accent} />
              )
            }
          />
        );
      })}
    </ScrollView>
  </Sheet>
);

const styles = StyleSheet.create({
  options: { paddingHorizontal: layout.gutter },
});

export default PickerSheet;
