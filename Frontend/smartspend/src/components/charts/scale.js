/** Rounds a chart's top value up to clean steps. Returns the ticks from 0 to the top. */
export const niceTicks = (max, steps = 3) => {
  if (!(max > 0)) return [0, 1];
  const rough = max / steps;
  const magnitude = 10 ** Math.floor(Math.log10(rough));
  const step = [1, 2, 2.5, 5, 10].find(m => m * magnitude >= rough) * magnitude;
  const count = Math.ceil(max / step);
  return Array.from({ length: count + 1 }, (_, index) => index * step);
};
