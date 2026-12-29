import React from 'react';
import { StatusBar } from 'react-native';
import { AuthProvider } from './src/context/AuthContext';
import RootNavigator from './src/navigation/RootNavigator';
import Toast from 'react-native-toast-message';
import toastConfig from './src/components/toastConfig';
import { colors } from './src/theme';

const App = () => (
  <AuthProvider>
    <StatusBar barStyle="light-content" backgroundColor={colors.bg} />
    <RootNavigator />
    <Toast config={toastConfig} />
  </AuthProvider>
);

export default App;
