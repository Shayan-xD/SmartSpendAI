import React from 'react';
import { StyleSheet } from 'react-native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import DashboardScreen from '../screens/DashboardScreen';
import ExpensesScreen from '../screens/ExpensesScreen';
import BudgetsScreen from '../screens/BudgetsScreen';
import GoalsScreen from '../screens/GoalsScreen';
import ChatScreen from '../screens/ChatScreen';
import Icon from '../components/icons/Icon';
import { colors, fonts } from '../theme';

const Stack = createNativeStackNavigator();
const Tab = createBottomTabNavigator();

const tabIcon =
  name =>
  ({ color }) =>
    <Icon name={name} size={22} color={color} />;

const MainTabs = () => (
  <Tab.Navigator
    screenOptions={{
      headerShown: false,
      sceneStyle: { backgroundColor: colors.bg },
      tabBarStyle: {
        backgroundColor: colors.bg,
        borderTopColor: colors.hairline,
        borderTopWidth: StyleSheet.hairlineWidth,
        elevation: 0,
        height: 64,
        paddingBottom: 10,
        paddingTop: 8,
      },
      tabBarActiveTintColor: colors.accent,
      tabBarInactiveTintColor: colors.textMuted,
      tabBarActiveBackgroundColor: 'transparent',
      tabBarLabelStyle: {
        fontFamily: fonts.medium,
        fontSize: 11,
        letterSpacing: 0.3,
      },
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
  </Tab.Navigator>
);

const AppNavigator = () => (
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
      options={{ animation: 'slide_from_bottom' }}
    />
  </Stack.Navigator>
);

export default AppNavigator;
