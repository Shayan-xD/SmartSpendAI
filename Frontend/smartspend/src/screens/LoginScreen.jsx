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
import { loginApi } from '../api/auth';
import Screen from '../components/Screen';
import TextField from '../components/TextField';
import PrimaryButton from '../components/PrimaryButton';
import Wordmark from '../components/Wordmark';
import { colors, fonts, layout, spacing, type } from '../theme';

const LoginScreen = ({ navigation }) => {
  const { login } = useAuth();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const handleLogin = async () => {
    if (!email.trim() || !password.trim()) {
      Toast.show({ type: 'error', text1: 'Please fill in all fields' });
      return;
    }
    setLoading(true);
    try {
      const response = await loginApi(email.trim(), password);
      await login(response);
    } catch (error) {
      Toast.show({ type: 'error', text1: error.message || 'Login failed' });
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
          <Wordmark />

          {/* Heading */}
          <View style={styles.headingBlock}>
            <Text style={styles.heading}>Welcome{'\n'}back.</Text>
            <Text style={styles.subtitle}>
              Sign in to see where your money went this month.
            </Text>
          </View>

          {/* Form */}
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
            placeholder="Your password"
            secure
          />

          <PrimaryButton
            title="Sign in"
            onPress={handleLogin}
            loading={loading}
            style={styles.button}
          />

          <View style={styles.switchRow}>
            <Text style={styles.mutedText}>New here? </Text>
            <TouchableOpacity
              onPress={() => navigation.navigate('Register')}
              hitSlop={spacing.xs}
              accessibilityRole="link"
            >
              <Text style={styles.link}>Create an account</Text>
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

  headingBlock: { marginTop: spacing.xxxl, marginBottom: spacing.xxl },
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

export default LoginScreen;
