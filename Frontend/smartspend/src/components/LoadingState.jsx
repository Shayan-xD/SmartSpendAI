import React from 'react';
import { View, StyleSheet } from 'react-native';
import Spinner from './Spinner';
import Wordmark from './Wordmark';
import { colors, spacing } from '../theme';

// App start: the wordmark with a small spinner while the saved session is read.
const LoadingState = () => (
  <View style={styles.centered} accessibilityLabel="Loading SmartSpend">
    <Wordmark size="lg" />
    <Spinner />
  </View>
);

const styles = StyleSheet.create({
  centered: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    gap: spacing.lg,
    backgroundColor: colors.bg,
  },
});

export default LoadingState;
