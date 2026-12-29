import React from 'react';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import DashboardScreen from '../screens/DashboardScreen';
import ExpensesScreen from '../screens/ExpensesScreen';
import BudgetsScreen from '../screens/BudgetsScreen';
import GoalsScreen from '../screens/GoalsScreen';
import ChatScreen from '../screens/ChatScreen';
import ProfileScreen from '../screens/ProfileScreen';
import EditNameScreen from '../screens/EditNameScreen';
import ChangePasswordScreen from '../screens/ChangePasswordScreen';
import Icon from '../components/icons/Icon';
import useReducedMotion from '../hooks/useReducedMotion';
import { borders, colors, icons, layout, spacing, type } from '../theme';

const Stack = createNativeStackNavigator();
const Tab = createBottomTabNavigator();

const tabIcon =
  name =>
  ({ color }) =>
    <Icon name={name} size={icons.lg} color={color} />;

const MainTabs = () => {
  const insets = useSafeAreaInsets();
  const reduced = useReducedMotion();

  return (
    <Tab.Navigator
      screenOptions={{
        headerShown: false,
        animation: reduced ? 'none' : 'fade',
        sceneStyle: { backgroundColor: colors.bg },
        // Android draws the app behind the system buttons, so the bar adds their height.
        tabBarStyle: {
          backgroundColor: colors.bg,
          borderTopColor: colors.hairline,
          borderTopWidth: borders.hairline,
          elevation: 0,
          height: layout.tabBar + insets.bottom,
          paddingTop: spacing.xxs,
          paddingBottom: insets.bottom + spacing.xxs,
        },
        tabBarActiveTintColor: colors.accent,
        tabBarInactiveTintColor: colors.textMuted,
        tabBarLabelStyle: type.caption,
      }}
    >
      <Tab.Screen
        name="Dashboard"
        component={DashboardScreen}
        options={{ tabBarIcon: tabIcon('home') }}
      />
      <Tab.Screen
        name="Expenses"
        component={ExpensesScreen}
        options={{ tabBarIcon: tabIcon('receipt') }}
      />
      <Tab.Screen
        name="Budgets"
        component={BudgetsScreen}
        options={{ tabBarIcon: tabIcon('wallet') }}
      />
      <Tab.Screen
        name="Goals"
        component={GoalsScreen}
        options={{ tabBarIcon: tabIcon('target') }}
      />
      <Tab.Screen
        name="Profile"
        component={ProfileScreen}
        options={{ tabBarIcon: tabIcon('user') }}
      />
    </Tab.Navigator>
  );
};

const AppNavigator = () => {
  const reduced = useReducedMotion();

  return (
    <Stack.Navigator
      screenOptions={{
        headerShown: false,
        contentStyle: { backgroundColor: colors.bg },
      }}
    >
      <Stack.Screen name="MainTabs" component={MainTabs} />
      <Stack.Screen
        name="Chat"
        component={ChatScreen}
        options={{ animation: reduced ? 'none' : 'slide_from_bottom' }}
      />
      <Stack.Screen
        name="EditName"
        component={EditNameScreen}
        options={{ animation: reduced ? 'none' : 'default' }}
      />
      <Stack.Screen
        name="ChangePassword"
        component={ChangePasswordScreen}
        options={{ animation: reduced ? 'none' : 'default' }}
      />
    </Stack.Navigator>
  );
};

export default AppNavigator;
