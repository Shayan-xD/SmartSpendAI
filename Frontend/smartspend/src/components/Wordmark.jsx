import React from 'react';
import { Text, StyleSheet } from 'react-native';
import { colors, fonts } from '../theme';

// Text-only wordmark: "smartspend" with an apricot full stop.
const Wordmark = ({ style }) => (
  <Text style={[styles.text, style]} accessibilityRole="header">
    smartspend<Text style={styles.dot}>.</Text>
  </Text>
);

const styles = StyleSheet.create({
  text: {
    fontFamily: fonts.semibold,
    fontSize: 20,
    lineHeight: 26,
    letterSpacing: -0.4,
    color: colors.text,
  },
  dot: { color: colors.accent },
});

export default Wordmark;
