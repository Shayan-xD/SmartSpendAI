import React, { useState } from 'react';
import { StyleSheet } from 'react-native';
import Toast from 'react-native-toast-message';
import { useAuth } from '../context/AuthContext';
import { registerApi } from '../api/auth';
import AuthLayout from '../components/AuthLayout';
import Button from '../components/Button';
import TextField from '../components/TextField';
import { spacing } from '../theme';

// Same minimum as RegisterRequest in the backend.
const MIN_PASSWORD_LENGTH = 8;

const RegisterScreen = ({ navigation }) => {
  const { login } = useAuth();
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [passwordError, setPasswordError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleRegister = async () => {
    if (!name.trim() || !email.trim() || !password.trim()) {
      Toast.show({ type: 'error', text1: 'Please fill in all fields' });
      return;
    }
    if (password.length < MIN_PASSWORD_LENGTH) {
      setPasswordError(
        `Password must be at least ${MIN_PASSWORD_LENGTH} characters`,
      );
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
    <AuthLayout
      title={'Start your\nnotebook.'}
      subtitle="One place for what you earn, spend and save."
      onBack={() => navigation.goBack()}
      switchText="Already have an account?"
      switchLabel="Sign in"
      onSwitch={() => navigation.navigate('Login')}
    >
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
        onChangeText={value => {
          setPassword(value);
          setPasswordError('');
        }}
        placeholder={`At least ${MIN_PASSWORD_LENGTH} characters`}
        error={passwordError}
        secure
      />

      <Button
        title="Create account"
        onPress={handleRegister}
        loading={loading}
        style={styles.button}
      />
    </AuthLayout>
  );
};

const styles = StyleSheet.create({
  button: { marginTop: spacing.xs },
});

export default RegisterScreen;
