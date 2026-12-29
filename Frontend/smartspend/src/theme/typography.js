// Android picks custom fonts by file name, not by fontWeight, so every weight
// is its own family. The PostScript names match, so iOS resolves them too.
export const fonts = {
  regular: 'Inter-Regular',
  medium: 'Inter-Medium',
  semibold: 'Inter-SemiBold',
  bold: 'Inter-Bold',
};

// Lining, equal-width digits so amounts line up in columns.
const tabular = { fontVariant: ['tabular-nums'] };

const style = (fontFamily, fontSize, lineHeight, extra) => ({
  fontFamily,
  fontSize,
  lineHeight,
  ...extra,
});

export const type = {
  // Words
  headline: style(fonts.semibold, 34, 42, { letterSpacing: -0.9 }), // sign in, register
  title: style(fonts.semibold, 28, 36, { letterSpacing: -0.6 }), // screen titles
  heading: style(fonts.semibold, 18, 24, { letterSpacing: -0.2 }), // sections
  body: style(fonts.regular, 15, 22),
  bodyStrong: style(fonts.medium, 15, 22),
  button: style(fonts.semibold, 15, 20),
  label: style(fonts.medium, 13, 18), // field labels, chips, day headers
  small: style(fonts.regular, 13, 18),
  caption: style(fonts.medium, 12, 16), // tags, tab labels, fine print

  // Money and other figures
  display: style(fonts.semibold, 40, 48, { letterSpacing: -1.2, ...tabular }),
  figure: style(fonts.semibold, 22, 28, { letterSpacing: -0.4, ...tabular }), // this month's totals
  amountLg: style(fonts.semibold, 18, 24, { letterSpacing: -0.2, ...tabular }),
  amount: style(fonts.medium, 15, 22, tabular),
  amountSm: style(fonts.medium, 13, 18, tabular),
};
