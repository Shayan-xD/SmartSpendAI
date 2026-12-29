import React, { useState } from 'react';
import {
  View,
  Text,
  TouchableOpacity,
  StyleSheet,
  ScrollView,
  KeyboardAvoidingView,
  Platform,
} from 'react-native';
import Toast from 'react-native-toast-message';
import { useAuth } from '../context/AuthContext';
import { registerApi } from '../api/auth';
import Screen from '../components/Screen';
import TextField from '../components/TextField';
import PrimaryButton from '../components/PrimaryButton';
import Wordmark from '../components/Wordmark';
import Icon from '../components/icons/Icon';
import { colors, fonts, layout, spacing, type } from '../theme';

const RegisterScreen = ({ navigation }) => {
  const { login } = useAuth();
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const handleRegister = async () => {
    if (!name.trim() || !email.trim() || !password.trim()) {
      Toast.show({ type: 'error', text1: 'Please fill in all fields' });
      return;
    }
    if (password.length < 6) {
      Toast.show({
        type: 'error',
        text1: 'Password must be at least 6 characters',
      });
      return;
    }
    setLoading(true);
    try {
      const response = await registerApi(name.trim(), email.trim(), password);
      await login(response);
    } catch (error) {
      Toast.show({
        type: 'error',
        text1: error.message || 'Registration failed',
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <Screen>
      <KeyboardAvoidingView
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
        style={styles.flex}
      >
        <ScrollView
          contentContainerStyle={styles.scrollContent}
          keyboardShouldPersistTaps="handled"
        >
          <View style={styles.topBar}>
            <TouchableOpacity
              onPress={() => navigation.goBack()}
              hitSlop={spacing.xs}
              style={styles.back}
              accessibilityRole="button"
              accessibilityLabel="Go back"
            >
              <Icon name="back" size={22} color={colors.text} />
            </TouchableOpacity>
            <Wordmark />
          </View>

          {/* Heading */}
          <View style={styles.headingBlock}>
            <Text style={styles.heading}>Start your{'\n'}notebook.</Text>
            <Text style={styles.subtitle}>
              One place for what you earn, spend and save.
            </Text>
          </View>

          {/* Form */}
          <TextField
            label="Full name"
            value={name}
            onChangeText={setName}
            placeholder="Your name"
            autoCapitalize="words"
          />
          <TextField
            label="Email"
            value={email}
            onChangeText={setEmail}
            placeholder="you@example.com"
            keyboardType="email-address"
            autoCapitalize="none"
          />
          <TextField
            label="Password"
            value={password}
            onChangeText={setPassword}
            placeholder="At least 6 characters"
            secure
          />

          <PrimaryButton
            title="Create account"
            onPress={handleRegister}
            loading={loading}
            style={styles.button}
          />

          <View style={styles.switchRow}>
            <Text style={styles.mutedText}>Already have an account? </Text>
            <TouchableOpacity
              onPress={() => navigation.navigate('Login')}
              hitSlop={spacing.xs}
              accessibilityRole="link"
            >
              <Text style={styles.link}>Sign in</Text>
            </TouchableOpacity>
          </View>
        </ScrollView>
      </KeyboardAvoidingView>
    </Screen>
  );
};

const styles = StyleSheet.create({
  flex: { flex: 1 },
  scrollContent: {
    flexGrow: 1,
    paddingHorizontal: layout.gutter,
    paddingTop: spacing.lg,
    paddingBottom: spacing.xl,
  },

  topBar: { flexDirection: 'row', alignItems: 'center' },
  back: { marginRight: spacing.md },

  headingBlock: { marginTop: spacing.xxl, marginBottom: spacing.xxl },
  heading: { ...type.headline, color: colors.text },
  subtitle: {
    ...type.body,
    color: colors.textSecondary,
    marginTop: spacing.sm,
    maxWidth: 300,
  },

  button: { marginTop: spacing.md },

  switchRow: { flexDirection: 'row', marginTop: spacing.lg },
  mutedText: { ...type.small, fontSize: 14, color: colors.textMuted },
  link: {
    fontFamily: fonts.medium,
    fontSize: 14,
    color: colors.text,
    textDecorationLine: 'underline',
  },
});

export default RegisterScreen;
