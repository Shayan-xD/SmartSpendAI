// Warm dark palette. This is the only file in the app that holds colour values.

const colors = {
  bg: '#1A1620', // screen background, tab bar, status bar
  surface: '#241E2B', // raised: assistant bubble, input fill, toasts, sheets
  surfaceHigh: '#2E2736', // pressed rows, progress track, sheet handle
  hairline: '#3A3243', // dividers, underlines, borders

  text: '#F1EBE1', // warm cream
  textSecondary: '#B3A9BA',
  textMuted: '#8E8497', // lifted from #7F7589 to pass 4.5:1 on bg and surface

  accent: '#F0A35E', // warm apricot: buttons, active tab, user bubble
  onAccent: '#1A1620', // text and icons on accent

  expense: '#E07A6B', // soft coral: expenses, over budget
  income: '#E8CE8A', // pale gold: income, positive, goal progress
  warning: '#E8B04A', // amber: budget close to its limit
  danger: '#D2604F', // deeper coral: errors

  overlay: 'rgba(10, 8, 12, 0.6)', // scrim behind bottom sheets
};

export default colors;
