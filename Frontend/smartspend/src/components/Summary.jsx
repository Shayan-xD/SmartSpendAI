import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import Amount from './Amount';
import useCountUp from '../hooks/useCountUp';
import { colors, layout, spacing, type } from '../theme';

// The one large figure at the top of a screen, sitting straight on the background.
// It counts up to its value.
const Summary = ({ label, value, sign, tone, meta, children }) => {
  const shown = useCountUp(value);

  return (
    <View style={styles.wrap}>
      <Text style={styles.label}>{label}</Text>
      <Amount value={shown} size="display" sign={sign} tone={tone} />
      {!!meta && <Text style={styles.meta}>{meta}</Text>}
      {children}
    </View>
  );
};

const styles = StyleSheet.create({
  wrap: {
    paddingHorizontal: layout.gutter,
    paddingBottom: spacing.lg,
    gap: spacing.xxs,
  },
  label: { ...type.label, color: colors.textSecondary },
  meta: { ...type.small, color: colors.textSecondary },
});

export default Summary;
