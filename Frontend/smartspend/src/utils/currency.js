// The currency amounts are shown in. It changes the symbol only; the numbers are
// not converted. Codes and symbols match CurrencyCode in the backend.
export const CURRENCIES = {
  PKR: { name: 'Pakistani rupee', prefix: 'Rs. ' },
  USD: { name: 'US dollar', prefix: '$' },
  EUR: { name: 'Euro', prefix: '€' },
  GBP: { name: 'British pound', prefix: '£' },
  AED: { name: 'UAE dirham', prefix: 'AED ' },
  SAR: { name: 'Saudi riyal', prefix: 'SAR ' },
  INR: { name: 'Indian rupee', prefix: '₹' },
};

export const DEFAULT_CURRENCY = 'PKR';

// AuthContext sets this before it renders a user, so formatMoney can be called
// anywhere without passing the currency around.
let current = DEFAULT_CURRENCY;

export const setCurrency = code => {
  current = CURRENCIES[code] ? code : DEFAULT_CURRENCY;
};

export const getCurrencyPrefix = () => CURRENCIES[current].prefix;
