// Durations in ms. Nothing in the app runs longer than motion.slow, and nothing loops.
const motion = {
  fast: 100, // press feedback
  base: 200, // screens, bubbles, sheets, toasts
  slow: 280, // progress bars filling
  pressScale: 0.97,
  rise: 8, // how far content slides up as it appears
  sheetRise: 48,
};

export default motion;
