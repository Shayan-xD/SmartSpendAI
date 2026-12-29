// 4pt-based spacing scale.
export const spacing = {
  xxs: 4,
  xs: 8,
  sm: 12,
  md: 16,
  lg: 24,
  xl: 32,
  xxl: 48,
  xxxl: 64,
};

export const icons = {
  sm: 16, // inside chips, tags and small buttons
  md: 20, // buttons and rows
  lg: 24, // tab bar, empty states
};

export const layout = {
  gutter: 20, // left and right screen padding
  control: 52, // buttons and inputs
  controlSm: 40, // small buttons and chips
  touch: 44, // smallest touch target
  rowIcon: 40, // category icon circle in list rows
  avatar: 72, // initials on the profile
  bar: 6, // progress bar thickness
  tabBar: 60, // tab bar height above the system inset
  measure: 300, // widest line of supporting text
  // Bottom padding for scrollable content so the add button never covers the last row.
  listBottomInset: 52 + spacing.lg * 2,
};
