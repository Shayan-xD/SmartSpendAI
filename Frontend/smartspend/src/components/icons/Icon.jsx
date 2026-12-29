import React from 'react';
import Svg, { Circle, G, Path, Rect } from 'react-native-svg';

// Line icons on a 24x24 grid, drawn with react-native-svg so they take any colour.
// One stroke weight everywhere keeps the set consistent.
const ICONS = {
  // Categories
  food: (
    <>
      <Path d="M5 3v5a2 2 0 0 0 4 0V3" />
      <Path d="M7 3v18" />
      <Path d="M18 3c-1.8 1.2-3 3.6-3 6.5V14h3" />
      <Path d="M18 3v18" />
    </>
  ),
  fuel: (
    <>
      <Path d="M4 21V5.5A1.5 1.5 0 0 1 5.5 4h7A1.5 1.5 0 0 1 14 5.5V21" />
      <Path d="M3 21h12" />
      <Path d="M7 8h4v3H7z" />
      <Path d="M14 10h2a2 2 0 0 1 2 2v4a1.5 1.5 0 0 0 3 0V8l-3-3" />
    </>
  ),
  entertainment: (
    <>
      <Rect x={3} y={5} width={18} height={14} rx={2} />
      <Path d="M7 5v14" />
      <Path d="M17 5v14" />
      <Path d="M3 12h4" />
      <Path d="M17 12h4" />
    </>
  ),
  bills: (
    <>
      <Path d="M6 3h12v18l-3-2-3 2-3-2-3 2V3z" />
      <Path d="M9 8h6" />
      <Path d="M9 12h6" />
      <Path d="M9 16h3" />
    </>
  ),
  shopping: (
    <>
      <Path d="M5 8h14l-1 13H6L5 8z" />
      <Path d="M9 8V6a3 3 0 0 1 6 0v2" />
    </>
  ),
  healthcare: <Path d="M9 3h6v6h6v6h-6v6H9v-6H3V9h6z" />,
  travel: (
    <>
      <Rect x={3} y={7} width={18} height={13} rx={2} />
      <Path d="M9 7V5a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2" />
      <Path d="M3 13h18" />
    </>
  ),
  income: (
    <>
      <Path d="M12 20V6" />
      <Path d="M6 12l6-6 6 6" />
      <Path d="M5 4h14" />
    </>
  ),
  wallet: (
    <>
      <Rect x={3} y={6} width={18} height={14} rx={2} />
      <Path d="M3 10h18" />
      <Path d="M16 15h1" />
    </>
  ),

  // UI
  receipt: (
    <>
      <Path d="M6 3h12v18l-3-2-3 2-3-2-3 2V3z" />
      <Path d="M9 8h6" />
      <Path d="M9 12h6" />
    </>
  ),
  calendar: (
    <>
      <Rect x={3} y={5} width={18} height={16} rx={2} />
      <Path d="M3 10h18" />
      <Path d="M8 3v4" />
      <Path d="M16 3v4" />
    </>
  ),
  back: (
    <>
      <Path d="M19 12H5" />
      <Path d="M12 19l-7-7 7-7" />
    </>
  ),
  chevronLeft: <Path d="M15 18l-6-6 6-6" />,
  chevronRight: <Path d="M9 18l6-6-6-6" />,
  chevronDown: <Path d="M6 9l6 6 6-6" />,
  plus: (
    <>
      <Path d="M12 5v14" />
      <Path d="M5 12h14" />
    </>
  ),
  check: <Path d="M5 12.5l4.5 4.5L19 7.5" />,
  close: (
    <>
      <Path d="M6 6l12 12" />
      <Path d="M18 6L6 18" />
    </>
  ),
  alert: (
    <>
      <Circle cx={12} cy={12} r={9} />
      <Path d="M12 7.5v5" />
      <Path d="M12 16.2v.1" />
    </>
  ),
  info: (
    <>
      <Circle cx={12} cy={12} r={9} />
      <Path d="M12 11.5v5" />
      <Path d="M12 7.8v.1" />
    </>
  ),
  send: (
    <>
      <Path d="M12 19V5" />
      <Path d="M6 11l6-6 6 6" />
    </>
  ),
  logout: (
    <>
      <Path d="M15 4h3a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-3" />
      <Path d="M10 17l-5-5 5-5" />
      <Path d="M5 12h11" />
    </>
  ),

  user: (
    <>
      <Circle cx={12} cy={8} r={4} />
      <Path d="M4.5 20.5a7.5 7.5 0 0 1 15 0" />
    </>
  ),
  lock: (
    <>
      <Rect x={5} y={11} width={14} height={9} rx={2} />
      <Path d="M8 11V8a4 4 0 0 1 8 0v3" />
    </>
  ),
  coins: (
    <>
      <Circle cx={9} cy={9} r={6} />
      <Path d="M16.5 9.6a6 6 0 1 1-6.9 6.9" />
    </>
  ),
  arrowUp: (
    <>
      <Path d="M12 19V5" />
      <Path d="M6 11l6-6 6 6" />
    </>
  ),
  arrowDown: (
    <>
      <Path d="M12 5v14" />
      <Path d="M6 13l6 6 6-6" />
    </>
  ),

  // Tab bar
  home: (
    <>
      <Path d="M4 10.5L12 4l8 6.5" />
      <Path d="M6 9v11h12V9" />
      <Path d="M10 20v-6h4v6" />
    </>
  ),
  target: (
    <>
      <Circle cx={12} cy={12} r={9} />
      <Circle cx={12} cy={12} r={5} />
      <Circle cx={12} cy={12} r={1} />
    </>
  ),
};

export const iconNames = Object.keys(ICONS);

const Icon = ({ name, size = 24, color, strokeWidth = 1.75 }) => (
  <Svg width={size} height={size} viewBox="0 0 24 24">
    <G
      fill="none"
      stroke={color}
      strokeWidth={strokeWidth}
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      {ICONS[name] || ICONS.wallet}
    </G>
  </Svg>
);

export default Icon;
