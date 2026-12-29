import React from 'react';
import { ActivityIndicator, StyleSheet, Text } from 'react-native';
import useReducedMotion from '../hooks/useReducedMotion';
import { colors, type } from '../theme';

// The system spinner, or a still "Loading" when reduce motion is on.
const Spinner = ({ color = colors.accent, size = 'small' }) => {
  const reduced = useReducedMotion();
  return reduced ? (
    <Text style={[styles.text, { color }]}>Loading</Text>
  ) : (
    <ActivityIndicator color={color} size={size} />
  );
};

const styles = StyleSheet.create({
  text: { ...type.label },
});

export default Spinner;
