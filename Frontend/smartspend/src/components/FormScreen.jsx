import React from 'react';
import {
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  StyleSheet,
} from 'react-native';
import Button from './Button';
import Screen from './Screen';
import ScreenHeader from './ScreenHeader';
import { layout, spacing } from '../theme';

// A short form opened on top of the tabs: back button, title, fields and one button.
const FormScreen = ({
  title,
  onBack,
  submitLabel,
  onSubmit,
  saving,
  children,
}) => (
  <Screen>
    <KeyboardAvoidingView
      behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      style={styles.flex}
    >
      <ScreenHeader compact title={title} onBack={onBack} />
      <ScrollView
        contentContainerStyle={styles.form}
        keyboardShouldPersistTaps="handled"
        showsVerticalScrollIndicator={false}
      >
        {children}
        <Button
          title={submitLabel}
          onPress={onSubmit}
          loading={saving}
          style={styles.button}
        />
      </ScrollView>
    </KeyboardAvoidingView>
  </Screen>
);

const styles = StyleSheet.create({
  flex: { flex: 1 },
  form: {
    paddingHorizontal: layout.gutter,
    paddingVertical: spacing.sm,
    gap: spacing.md,
  },
  button: { marginTop: spacing.xs },
});

export default FormScreen;
