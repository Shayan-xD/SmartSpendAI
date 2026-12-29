import React from 'react';
import { StyleSheet } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { colors } from '../theme';

const TAB_EDGES = ['top', 'left', 'right'];

// Screen root: safe area on the warm ink background.
// tab leaves the bottom edge to the tab bar, which already clears the system buttons.
const Screen = ({ children, tab = false }) => (
  <SafeAreaView style={styles.screen} edges={tab ? TAB_EDGES : undefined}>
    {children}
  </SafeAreaView>
);

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.bg },
});

export default Screen;
