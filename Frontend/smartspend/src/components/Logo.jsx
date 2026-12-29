import React from 'react';
import Svg, { Path } from 'react-native-svg';
import { colors } from '../theme';

// The mark from Design/logo/smartspend-mark.svg, cropped to its edges:
// a coin shaped like a chat bubble, with rising bars inside.
const Logo = ({ size = 28 }) => (
  <Svg width={size} height={size} viewBox="56 44 400 402">
    <Path
      fill={colors.accent}
      d="M190.3 420.4A192 192 0 1 0 89.7 336Q98 392 74 428Q66 443 84 442Q140 440 190.3 420.4Z"
    />
    <Path
      fill={colors.onAccent}
      d="M174 276H190A14 14 0 0 1 204 290V328A14 14 0 0 1 190 342H174A14 14 0 0 1 160 328V290A14 14 0 0 1 174 276ZM248 222H264A14 14 0 0 1 278 236V328A14 14 0 0 1 264 342H248A14 14 0 0 1 234 328V236A14 14 0 0 1 248 222ZM322 194H338A14 14 0 0 1 352 208V328A14 14 0 0 1 338 342H322A14 14 0 0 1 308 328V208A14 14 0 0 1 322 194ZM305 148A25 25 0 1 0 355 148A25 25 0 1 0 305 148Z"
    />
  </Svg>
);

export default Logo;
