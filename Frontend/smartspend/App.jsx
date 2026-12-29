import React from 'react';
import { StatusBar } from 'react-native';
import { AuthProvider } from './src/context/AuthContext';
import RootNavigator from './src/navigation/RootNavigator';
import Toast from 'react-native-toast-message';
import toastConfig from './src/components/toastConfig';
import useReducedMotion from './src/hooks/useReducedMotion';
import { colors, motion, spacing } from './src/theme';

const App = () => {
  const reduced = useReducedMotion();

  return (
    <AuthProvider>
      <StatusBar barStyle="light-content" backgroundColor={colors.bg} />
      <RootNavigator />
      <Toast
        config={toastConfig}
        topOffset={spacing.xxl}
        animationConfig={{
          type: 'timing',
          duration: reduced ? 0 : motion.base,
        }}
      />
    </AuthProvider>
  );
};

export default App;
