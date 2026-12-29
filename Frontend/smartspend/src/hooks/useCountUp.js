import { useEffect, useRef, useState } from 'react';
import useReducedMotion from './useReducedMotion';
import { motion } from '../theme';

/** Counts from the last shown value (0 at first) to value. Whole numbers until the end. */
const useCountUp = value => {
  const target = Number(value) || 0;
  const reduced = useReducedMotion();
  const [shown, setShown] = useState(0);
  const from = useRef(0);

  useEffect(() => {
    if (reduced || from.current === target) {
      from.current = target;
      setShown(target);
      return undefined;
    }
    const start = from.current;
    let startedAt = null;
    let frame = requestAnimationFrame(function step(now) {
      startedAt = startedAt ?? now;
      const progress = Math.min((now - startedAt) / motion.chart, 1);
      const eased = 1 - (1 - progress) ** 3;
      const next =
        progress === 1 ? target : Math.round(start + (target - start) * eased);
      from.current = next;
      setShown(next);
      if (progress < 1) frame = requestAnimationFrame(step);
    });
    return () => cancelAnimationFrame(frame);
  }, [reduced, target]);

  return shown;
};

export default useCountUp;
