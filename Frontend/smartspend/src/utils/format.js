// Display formatting shared by every screen.
import { getCurrencyPrefix } from './currency';

const MONTHS = [
  'Jan',
  'Feb',
  'Mar',
  'Apr',
  'May',
  'Jun',
  'Jul',
  'Aug',
  'Sep',
  'Oct',
  'Nov',
  'Dec',
];

/**
 * "Rs. 1,200" or "Rs. 1,250.50", in the user's currency. Whole amounts have no decimals.
 * sign: 'negative' prefixes a minus, 'positive' prefixes "+".
 * decimals: true always shows two decimals, for columns that mix both.
 */
export const formatMoney = (amount, { sign, decimals = false } = {}) => {
  const value = Math.abs(Number(amount) || 0);
  const whole = !decimals && Number.isInteger(value);
  const text = value.toLocaleString('en-PK', {
    minimumFractionDigits: whole ? 0 : 2,
    maximumFractionDigits: whole ? 0 : 2,
  });
  const prefix =
    sign === 'negative' ? '\u2212' : sign === 'positive' ? '+' : '';
  return `${prefix}${getCurrencyPrefix()}${text}`;
};

/** "950", "12K" or "1.2M", for chart axes. */
export const formatCompact = value => {
  const short = (amount, unit) => `${Number(amount.toFixed(1))}${unit}`;
  if (value >= 1e6) return short(value / 1e6, 'M');
  if (value >= 1e4) return short(value / 1e3, 'K');
  return Math.round(value).toLocaleString('en-PK');
};

/** "Jan" for month 1. */
export const monthName = month => MONTHS[month - 1] || '';

/** True if any amount in a column has a fraction, so all of them should show decimals. */
export const needsDecimals = amounts =>
  amounts.some(amount => !Number.isInteger(Number(amount) || 0));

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
  return `${date.getDate()} ${MONTHS[date.getMonth()]}`;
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

/** "12 Oct 2026" */
export const formatDayLabel = date =>
  `${date.getDate()} ${MONTHS[date.getMonth()]} ${date.getFullYear()}`;

/** "Today", "Yesterday" or "12 Oct 2026". */
export const dayGroupLabel = (date, now = new Date()) => {
  if (!date) return 'No date';
  const diffDays = Math.round((startOfDay(now) - startOfDay(date)) / 86400000);
  if (diffDays === 0) return 'Today';
  if (diffDays === 1) return 'Yesterday';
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
