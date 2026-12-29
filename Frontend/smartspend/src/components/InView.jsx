import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useRef,
  useState,
} from 'react';
import { useWindowDimensions, View } from 'react-native';

const ScrollContext = createContext(null);

/** Lets InView know when a ScrollView moves. Spread scrollProps onto the ScrollView. */
export const useScrollReveal = () => {
  const [listeners] = useState(() => new Set());
  const onScroll = useCallback(
    () => listeners.forEach(listener => listener()),
    [listeners],
  );
  const scrollProps = useMemo(
    () => ({ onScroll, scrollEventThrottle: 100 }),
    [onScroll],
  );
  return { listeners, scrollProps };
};

export const ScrollReveal = ScrollContext.Provider;

// Tells its child, once, that it has scrolled onto the screen, so a chart further
// down draws when it is seen. children is a function: visible => node.
const InView = ({ children }) => {
  const listeners = useContext(ScrollContext);
  const { height } = useWindowDimensions();
  const ref = useRef(null);
  const [visible, setVisible] = useState(false);

  const check = useCallback(() => {
    ref.current?.measureInWindow((x, y, width, ownHeight) => {
      if (ownHeight > 0 && y < height * 0.8) setVisible(true);
    });
  }, [height]);

  useEffect(() => {
    if (visible || !listeners) return undefined;
    listeners.add(check);
    return () => listeners.delete(check);
  }, [check, listeners, visible]);

  return (
    <View ref={ref} onLayout={check} collapsable={false}>
      {children(visible)}
    </View>
  );
};

export default InView;
