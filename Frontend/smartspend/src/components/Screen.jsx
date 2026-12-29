import React from 'react';
import { StyleSheet } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { colors } from '../theme';

// Screen root: safe area on the warm ink background.
const Screen = ({ children, style, edges }) => (
  <SafeAreaView style={[styles.screen, style]} edges={edges}>
    {children}
  </SafeAreaView>
);

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.bg },
});

export default Screen;
