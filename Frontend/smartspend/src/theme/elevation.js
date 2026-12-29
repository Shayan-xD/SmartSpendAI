import colors from './colors';

// Depth comes from surface colour. Only things that float over content get a shadow.
const elevation = {
  floating: {
    elevation: 4,
    shadowColor: colors.bg,
    shadowOpacity: 0.4,
    shadowRadius: 8,
    shadowOffset: { width: 0, height: 4 },
  },
};

export default elevation;
