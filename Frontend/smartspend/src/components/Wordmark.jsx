import React from 'react';
import { Text, StyleSheet } from 'react-native';
import { colors, type } from '../theme';

// Text-only wordmark: "smartspend" with an apricot full stop. size: 'md' | 'lg'.
const Wordmark = ({ size = 'md' }) => (
  <Text style={[styles.text, size === 'lg' && styles.large]}>
    smartspend<Text style={styles.dot}>.</Text>
  </Text>
);

const styles = StyleSheet.create({
  text: { ...type.heading, color: colors.text },
  large: { ...type.title },
  dot: { color: colors.accent },
});

export default Wordmark;
