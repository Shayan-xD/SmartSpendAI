// Durations in ms. Only charts and counting numbers run longer than motion.slow, and nothing loops.
const motion = {
  fast: 100, // press feedback
  base: 200, // screens, bubbles, sheets, toasts
  slow: 280, // progress bars filling
  chart: 700, // charts drawing in, headline numbers counting up
  pressScale: 0.97,
  rise: 8, // how far content slides up as it appears
  sheetRise: 48,
};

export default motion;
