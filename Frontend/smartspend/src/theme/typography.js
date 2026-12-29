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

export const type = {
  display: {
    fontFamily: fonts.semibold,
    fontSize: 44,
    lineHeight: 52,
    letterSpacing: -1.5,
    ...tabular,
  },
  headline: {
    fontFamily: fonts.semibold,
    fontSize: 40,
    lineHeight: 48,
    letterSpacing: -1.2,
  },
  title: {
    fontFamily: fonts.semibold,
    fontSize: 32,
    lineHeight: 40,
    letterSpacing: -0.8,
  },
  heading: { fontFamily: fonts.semibold, fontSize: 18, lineHeight: 26 },
  body: { fontFamily: fonts.regular, fontSize: 15, lineHeight: 24 },
  bodyStrong: { fontFamily: fonts.medium, fontSize: 15, lineHeight: 24 },
  small: { fontFamily: fonts.regular, fontSize: 13, lineHeight: 20 },
  label: {
    fontFamily: fonts.semibold,
    fontSize: 11,
    lineHeight: 16,
    letterSpacing: 1.4,
    textTransform: 'uppercase',
  },
  amount: {
    fontFamily: fonts.medium,
    fontSize: 15,
    lineHeight: 22,
    ...tabular,
  },
  amountLg: {
    fontFamily: fonts.medium,
    fontSize: 24,
    lineHeight: 30,
    letterSpacing: -0.5,
    ...tabular,
  },
};
