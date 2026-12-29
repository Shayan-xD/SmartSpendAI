import React from 'react';
import { View, ActivityIndicator, StyleSheet } from 'react-native';
import { colors } from '../theme';

// Full-screen loading: a small apricot spinner on the background.
const LoadingState = () => (
  <View style={styles.centered} accessibilityLabel="Loading">
    <ActivityIndicator color={colors.accent} />
  </View>
);

const styles = StyleSheet.create({
  centered: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: colors.bg,
  },
});

export default LoadingState;
