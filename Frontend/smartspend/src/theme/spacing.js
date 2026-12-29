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

export const layout = {
  gutter: 20, // left and right screen padding
  rowIcon: 36, // category icon circle in list rows
  addButton: 52,
  // Bottom padding for scrollable content so the add button never covers the last row.
  listBottomInset: 52 + spacing.lg * 2,
};
