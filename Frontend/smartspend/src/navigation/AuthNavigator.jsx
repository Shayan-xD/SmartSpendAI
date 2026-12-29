import React from 'react';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import LoginScreen from '../screens/LoginScreen';
import RegisterScreen from '../screens/RegisterScreen';
import useReducedMotion from '../hooks/useReducedMotion';
import { colors } from '../theme';

const Stack = createNativeStackNavigator();

const AuthNavigator = () => {
  const reduced = useReducedMotion();

  return (
    <Stack.Navigator
      screenOptions={{
        headerShown: false,
        animation: reduced ? 'none' : 'default',
        contentStyle: { backgroundColor: colors.bg },
      }}
    >
      <Stack.Screen name="Login" component={LoginScreen} />
      <Stack.Screen name="Register" component={RegisterScreen} />
    </Stack.Navigator>
  );
};

export default AuthNavigator;
