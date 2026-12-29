import React from 'react';
import {
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import Button from './Button';
import FadeIn from './FadeIn';
import IconButton from './IconButton';
import Screen from './Screen';
import Wordmark from './Wordmark';
import { colors, layout, spacing, type } from '../theme';

// Shared frame for Sign in and Register: wordmark, heading, form,
// then a line that switches to the other screen.
const AuthLayout = ({
  title,
  subtitle,
  onBack,
  switchText,
  switchLabel,
  onSwitch,
  children,
}) => (
  <Screen>
    <KeyboardAvoidingView
      behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      style={styles.flex}
    >
      <ScrollView
        contentContainerStyle={styles.scrollContent}
        keyboardShouldPersistTaps="handled"
        showsVerticalScrollIndicator={false}
      >
        <View style={styles.topBar}>
          {onBack && (
            <IconButton
              icon="back"
              label="Go back"
              onPress={onBack}
              style={styles.back}
            />
          )}
          <Wordmark />
        </View>

        <FadeIn>
          <View style={styles.headingBlock}>
            <Text style={styles.heading} accessibilityRole="header">
              {title}
            </Text>
            <Text style={styles.subtitle}>{subtitle}</Text>
          </View>

          <View style={styles.form}>{children}</View>

          <View style={styles.switchRow}>
            <Text style={styles.switchText}>{switchText}</Text>
            <Button
              title={switchLabel}
              variant="ghost"
              size="sm"
              onPress={onSwitch}
            />
          </View>
        </FadeIn>
      </ScrollView>
    </KeyboardAvoidingView>
  </Screen>
);

const styles = StyleSheet.create({
  flex: { flex: 1 },
  scrollContent: {
    flexGrow: 1,
    paddingHorizontal: layout.gutter,
    paddingTop: spacing.sm,
    paddingBottom: spacing.xl,
  },
  topBar: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.xs,
    minHeight: layout.touch,
  },
  back: { marginLeft: -spacing.sm },
  headingBlock: {
    marginTop: spacing.xxl,
    marginBottom: spacing.xl,
    gap: spacing.xs,
  },
  heading: { ...type.headline, color: colors.text },
  subtitle: {
    ...type.body,
    color: colors.textSecondary,
    maxWidth: layout.measure,
  },
  form: { gap: spacing.md },
  switchRow: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    alignItems: 'center',
    columnGap: spacing.xs,
    marginTop: spacing.md,
  },
  switchText: { ...type.body, color: colors.textSecondary },
});

export default AuthLayout;
