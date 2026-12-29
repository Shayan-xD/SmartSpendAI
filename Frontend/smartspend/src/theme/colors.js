// Warm dark palette. This is the only file in the app that holds colour values.
// Every text colour passes WCAG AA (4.5:1) on bg, surface and surfaceHigh.

const colors = {
  // Backgrounds
  bg: '#1A1620', // screen background, tab bar, status bar
  surface: '#241E2B', // cards, inputs, sheets, toasts, assistant bubble
  surfaceHigh: '#2E2736', // pressed rows, chips, tracks, skeletons

  // Borders
  hairline: '#3A3243', // dividers and card edges
  outline: '#7A6F84', // input edges, 3:1 against every background

  // Text levels
  text: '#F1EBE1', // warm cream
  textSecondary: '#B3A9BA',
  textMuted: '#9C92A5',

  // Brand
  accent: '#F0A35E', // warm apricot: primary actions, active tab, user bubble
  onAccent: '#1A1620',

  // Meaning. Each hue has one job, and a dark tint for tag backgrounds.
  income: '#A8C48E', // sage: money in
  expense: '#E88474', // coral: money out
  success: '#A8C48E',
  successSoft: '#2C3029',
  warning: '#EBC15A', // amber: close to a limit
  warningSoft: '#383024',
  danger: '#E88474', // over a limit, errors
  dangerSoft: '#3A2529',

  // Chart identity: one fixed colour per spending category, never reused for meaning.
  // Lightness, chroma and colour-blind separation were checked against surface.
  categories: {
    Food: '#D37000',
    Bills: '#769BE5',
    Shopping: '#E36D94',
    Healthcare: '#0E936B',
    Fuel: '#7D6B08',
    Entertainment: '#7459AB',
    Travel: '#A04148',
  },
  categoryOther: '#7A6F84',

  overlay: 'rgba(10, 8, 12, 0.6)', // scrim behind bottom sheets
};

export default colors;
