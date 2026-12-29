import React, { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
} from 'react-native';
import { colors, fonts, spacing, type } from '../theme';

// Minimal field: small label, no box, a hairline underline that turns apricot on focus.
// secure adds a Show/Hide toggle. Any other TextInput props pass straight through.
const TextField = ({
  label,
  secure = false,
  style,
  onFocus,
  onBlur,
  ...inputProps
}) => {
  const [focused, setFocused] = useState(false);
  const [hidden, setHidden] = useState(true);

  return (
    <View style={[styles.group, style]}>
      {!!label && (
        <Text style={[styles.label, focused && styles.labelFocused]}>
          {label}
        </Text>
      )}
      <View style={[styles.field, focused && styles.fieldFocused]}>
        <TextInput
          {...inputProps}
          style={styles.input}
          placeholderTextColor={colors.textMuted}
          selectionColor={colors.accent}
          cursorColor={colors.accent}
          secureTextEntry={secure && hidden}
          onFocus={event => {
            setFocused(true);
            onFocus?.(event);
          }}
          onBlur={event => {
            setFocused(false);
            onBlur?.(event);
          }}
        />
        {secure && (
          <TouchableOpacity
            onPress={() => setHidden(h => !h)}
            accessibilityRole="button"
            accessibilityLabel={hidden ? 'Show password' : 'Hide password'}
            hitSlop={spacing.xs}
          >
            <Text style={styles.toggle}>{hidden ? 'Show' : 'Hide'}</Text>
          </TouchableOpacity>
        )}
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  group: { marginBottom: spacing.lg },
  label: { ...type.label, color: colors.textMuted },
  labelFocused: { color: colors.accent },
  field: {
    flexDirection: 'row',
    alignItems: 'center',
    minHeight: 48,
    borderBottomWidth: 1,
    borderBottomColor: colors.hairline,
  },
  fieldFocused: { borderBottomColor: colors.accent },
  input: {
    flex: 1,
    fontFamily: fonts.regular,
    fontSize: 17,
    color: colors.text,
    paddingHorizontal: 0,
    paddingVertical: spacing.sm,
  },
  toggle: {
    fontFamily: fonts.medium,
    fontSize: 13,
    color: colors.textSecondary,
    marginLeft: spacing.xs,
  },
});

export default TextField;
