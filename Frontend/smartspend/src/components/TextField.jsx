import React, { useState } from 'react';
import { View, Text, TextInput, StyleSheet } from 'react-native';
import Button from './Button';
import { borders, colors, layout, radii, spacing, type } from '../theme';

// The only text input in the app: label above a filled box whose edge turns apricot
// on focus. secure adds a Show/Hide toggle. right puts a node inside the box.
// Any other TextInput props pass straight through.
const TextField = ({
  label,
  secure = false,
  multiline = false,
  right,
  style,
  onFocus,
  onBlur,
  ...inputProps
}) => {
  const [focused, setFocused] = useState(false);
  const [hidden, setHidden] = useState(true);

  return (
    <View style={style}>
      {!!label && <Text style={styles.label}>{label}</Text>}
      <View
        style={[
          styles.field,
          multiline && styles.fieldMultiline,
          focused && styles.fieldFocused,
        ]}
      >
        <TextInput
          accessibilityLabel={label}
          {...inputProps}
          multiline={multiline}
          style={[styles.input, multiline && styles.inputMultiline]}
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
          <Button
            title={hidden ? 'Show' : 'Hide'}
            variant="ghost"
            size="sm"
            onPress={() => setHidden(h => !h)}
            accessibilityLabel={hidden ? 'Show password' : 'Hide password'}
            style={styles.toggle}
          />
        )}
        {right}
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  label: {
    ...type.label,
    color: colors.textSecondary,
    marginBottom: spacing.xs,
  },
  field: {
    flexDirection: 'row',
    alignItems: 'center',
    minHeight: layout.control,
    backgroundColor: colors.surface,
    borderWidth: borders.thin,
    borderColor: colors.outline,
    borderRadius: radii.md,
  },
  fieldFocused: { borderColor: colors.accent },
  fieldMultiline: { alignItems: 'flex-end', padding: spacing.xxs },
  // No lineHeight: Android misplaces the caret in single-line inputs that set one.
  input: {
    flex: 1,
    fontFamily: type.body.fontFamily,
    fontSize: type.body.fontSize,
    color: colors.text,
    paddingHorizontal: spacing.md,
    paddingVertical: spacing.sm,
  },
  inputMultiline: {
    lineHeight: type.body.lineHeight,
    maxHeight: type.body.lineHeight * 5,
    paddingHorizontal: spacing.sm,
  },
  toggle: { paddingHorizontal: spacing.md },
});

export default TextField;
