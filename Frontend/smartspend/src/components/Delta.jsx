import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import Icon from './icons/Icon';
import { colors, icons, spacing, type } from '../theme';

// Change against last month: an arrow, the size of the change and what it is compared with.
// value is null when last month has nothing to compare with.
// goodWhenUp decides the colour: more income is good, more spending isn't.
const Delta = ({ value, unit = '%', versus, goodWhenUp = true }) => {
  if (value === null || value === undefined) {
    return <Text style={styles.text}>{`No ${versus} figures`}</Text>;
  }
  const rounded = Math.round(Number(value));
  if (rounded === 0) {
    return <Text style={styles.text}>{`Same as ${versus}`}</Text>;
  }
  const up = rounded > 0;
  const color = up === goodWhenUp ? colors.success : colors.danger;
  return (
    <View
      style={styles.row}
      accessible
      accessibilityLabel={`${up ? 'Up' : 'Down'} ${Math.abs(
        rounded,
      )}${unit} from ${versus}`}
    >
      <Icon name={up ? 'arrowUp' : 'arrowDown'} size={icons.sm} color={color} />
      <Text style={styles.text}>
        <Text style={[styles.value, { color }]}>
          {Math.abs(rounded)}
          {unit}
        </Text>
        {` vs ${versus}`}
      </Text>
    </View>
  );
};

const styles = StyleSheet.create({
  row: { flexDirection: 'row', alignItems: 'center', gap: spacing.xxs },
  text: { ...type.small, color: colors.textMuted },
  value: { ...type.amountSm },
});

export default Delta;
