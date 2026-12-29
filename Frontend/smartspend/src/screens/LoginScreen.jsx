import React, { useState } from 'react';
import { StyleSheet } from 'react-native';
import Toast from 'react-native-toast-message';
import { useAuth } from '../context/AuthContext';
import { loginApi } from '../api/auth';
import AuthLayout from '../components/AuthLayout';
import Button from '../components/Button';
import TextField from '../components/TextField';
import { spacing } from '../theme';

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
    <AuthLayout
      title={'Welcome\nback.'}
      subtitle="Sign in to see where your money went this month."
      switchText="New here?"
      switchLabel="Create an account"
      onSwitch={() => navigation.navigate('Register')}
    >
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

      <Button
        title="Sign in"
        onPress={handleLogin}
        loading={loading}
        style={styles.button}
      />
    </AuthLayout>
  );
};

const styles = StyleSheet.create({
  button: { marginTop: spacing.xs },
});

export default LoginScreen;
