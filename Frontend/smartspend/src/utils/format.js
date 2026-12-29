// Display formatting shared by the redesigned screens.

const MONTHS = [
  'JAN',
  'FEB',
  'MAR',
  'APR',
  'MAY',
  'JUN',
  'JUL',
  'AUG',
  'SEP',
  'OCT',
  'NOV',
  'DEC',
];

/**
 * "Rs. 1,200" or "Rs. 1,250.50". Whole amounts have no decimals.
 * sign: 'negative' prefixes "-", 'positive' prefixes "+".
 */
export const formatMoney = (amount, { sign } = {}) => {
  const value = Math.abs(Number(amount) || 0);
  const whole = Number.isInteger(value);
  const text = value.toLocaleString('en-PK', {
    minimumFractionDigits: whole ? 0 : 2,
    maximumFractionDigits: whole ? 0 : 2,
  });
  const prefix = sign === 'negative' ? '-' : sign === 'positive' ? '+' : '';
  return `${prefix}Rs. ${text}`;
};

/**
 * Parses a backend LocalDate as a LOCAL calendar date.
 * Accepts "2026-10-15" or [2026, 10, 15]. new Date("2026-10-15") would be UTC
 * midnight, which lands on the previous day in negative-offset time zones.
 */
export const parseLocalDate = value => {
  if (Array.isArray(value) && value.length >= 3) {
    return new Date(value[0], value[1] - 1, value[2]);
  }
  if (typeof value === 'string') {
    const match = /^(\d{4})-(\d{2})-(\d{2})/.exec(value);
    if (match) {
      return new Date(Number(match[1]), Number(match[2]) - 1, Number(match[3]));
    }
  }
  return null;
};

const MONTH_NAMES = [
  'January',
  'February',
  'March',
  'April',
  'May',
  'June',
  'July',
  'August',
  'September',
  'October',
  'November',
  'December',
];

/** "October 2026" */
export const formatMonthYear = date =>
  `${MONTH_NAMES[date.getMonth()]} ${date.getFullYear()}`;

/** "12 Oct" for a backend LocalDate; "" if it can't be parsed. */
export const formatShortDate = value => {
  const date = parseLocalDate(value);
  if (!date) return '';
  const month = MONTHS[date.getMonth()];
  return `${date.getDate()} ${month[0]}${month.slice(1).toLowerCase()}`;
};

const PAYMENT_METHODS = {
  CASH: 'Cash',
  DEBIT_CARD: 'Debit card',
  CREDIT_CARD: 'Credit card',
  BANK_TRANSFER: 'Bank transfer',
  MOBILE_WALLET: 'Mobile wallet',
  ONLINE_PAYMENT: 'Online payment',
  OTHER: 'Other',
};

/** "CREDIT_CARD" -> "Credit card". Unknown values are returned as-is. */
export const formatPaymentMethod = method =>
  PAYMENT_METHODS[method] || method || '';

const startOfDay = date =>
  new Date(date.getFullYear(), date.getMonth(), date.getDate());

/** "12 OCT 2026" */
export const formatDayLabel = date =>
  `${date.getDate()} ${MONTHS[date.getMonth()]} ${date.getFullYear()}`;

/** "TODAY", "YESTERDAY" or "12 OCT 2026". */
export const dayGroupLabel = (date, now = new Date()) => {
  if (!date) return 'NO DATE';
  const diffDays = Math.round((startOfDay(now) - startOfDay(date)) / 86400000);
  if (diffDays === 0) return 'TODAY';
  if (diffDays === 1) return 'YESTERDAY';
  return formatDayLabel(date);
};

/**
 * Groups items by calendar day, newest day first. Items keep their original
 * order inside a day. Returns [{ key, label, items }].
 */
export const groupByDay = (items, getDate, now = new Date()) => {
  const groups = new Map();
  items.forEach(item => {
    const date = parseLocalDate(getDate(item));
    const key = date ? startOfDay(date).getTime() : -Infinity;
    if (!groups.has(key)) {
      groups.set(key, {
        key: String(key),
        label: dayGroupLabel(date, now),
        items: [],
      });
    }
    groups.get(key).items.push(item);
  });
  return [...groups.entries()]
    .sort((a, b) => b[0] - a[0])
    .map(([, group]) => group);
};
