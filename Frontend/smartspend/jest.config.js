module.exports = {
  preset: '@react-native/jest-preset',
  // Merged with the preset's transforms, so its image rule still applies.
  transform: {
    '^.+\\.(js|jsx|ts|tsx)$': 'babel-jest',
  },
  // These packages ship untranspiled ES modules, so Babel must convert them.
  transformIgnorePatterns: [
    'node_modules/(?!((jest-)?react-native|@react-native(-community)?|@react-native-async-storage|@react-navigation|react-native-toast-message)/)',
  ],
  setupFiles: ['./jest.setup.js'],
};
