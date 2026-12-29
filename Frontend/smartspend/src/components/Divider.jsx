import React from 'react';
import { StyleSheet, View } from 'react-native';
import { borders, colors } from '../theme';

const Divider = ({ style }) => <View style={[styles.line, style]} />;

const styles = StyleSheet.create({
  line: { height: borders.hairline, backgroundColor: colors.hairline },
});

export default Divider;
