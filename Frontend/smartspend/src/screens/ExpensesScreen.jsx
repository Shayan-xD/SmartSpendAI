import React, { useEffect, useState, useCallback } from 'react';
import {
  View,
  Text,
  ScrollView,
  StyleSheet,
  RefreshControl,
  TouchableOpacity,
} from 'react-native';
import Toast from 'react-native-toast-message';
import { useAuth } from '../context/AuthContext';
import { getAllExpensesApi } from '../api/expenses';
import Screen from '../components/Screen';
import ScreenHeader from '../components/ScreenHeader';
import FilterBar from '../components/FilterBar';
import ListRow from '../components/ListRow';
import CategoryIcon from '../components/CategoryIcon';
import Amount from '../components/Amount';
import EmptyState from '../components/EmptyState';
import LoadingState from '../components/LoadingState';
import AddButton from '../components/AddButton';
import Icon from '../components/icons/Icon';
import { colors, layout, spacing, type } from '../theme';
import {
  formatMoney,
  formatMonthYear,
  formatPaymentMethod,
  groupByDay,
} from '../utils/format';

const PAGE_SIZE = 10;

const CATEGORIES = [
  'All',
  'Food',
  'Fuel',
  'Shopping',
  'Bills',
  'Entertainment',
  'Healthcare',
  'Travel',
];
const DATE_FILTERS = ['All', 'This Month', 'Last Month', 'This Year'];

const isThisMonth = dateStr => {
  const d = new Date(dateStr);
  const now = new Date();
  return (
    d.getMonth() === now.getMonth() && d.getFullYear() === now.getFullYear()
  );
};

const isLastMonth = dateStr => {
  const d = new Date(dateStr);
  const now = new Date();
  const last = new Date(now.getFullYear(), now.getMonth() - 1, 1);
  return (
    d.getMonth() === last.getMonth() && d.getFullYear() === last.getFullYear()
  );
};

const isThisYear = dateStr => {
  const d = new Date(dateStr);
  return d.getFullYear() === new Date().getFullYear();
};

// ─── Display helpers ─────────────────────────────────────────────────────────

// The period named by the active date filter, for the line under the total.
const periodLabel = dateFilter => {
  const now = new Date();
  if (dateFilter === 'This Month') return formatMonthYear(now);
  if (dateFilter === 'Last Month')
    return formatMonthYear(new Date(now.getFullYear(), now.getMonth() - 1, 1));
  if (dateFilter === 'This Year') return String(now.getFullYear());
  return 'All time';
};

const sumAmounts = items => items.reduce((sum, e) => sum + Number(e.amount), 0);

const ExpenseRow = ({ expense, divider }) => (
  <ListRow
    divider={divider}
    leading={<CategoryIcon category={expense.categoryName} />}
    title={expense.title}
    meta={[expense.categoryName, formatPaymentMethod(expense.paymentMethod)]
      .filter(Boolean)
      .join(' · ')}
    trailing={<Amount value={expense.amount} sign="negative" tone="expense" />}
    accessibilityLabel={`${expense.title}, ${
      expense.categoryName
    }, ${formatMoney(expense.amount, { sign: 'negative' })}`}
  />
);

const PageLink = ({ icon, label, onPress, disabled, iconAfter }) => (
  <TouchableOpacity
    style={[styles.pageLink, disabled && styles.pageLinkDisabled]}
    onPress={onPress}
    disabled={disabled}
    hitSlop={spacing.xs}
    accessibilityRole="button"
    accessibilityLabel={label}
    accessibilityState={{ disabled }}
  >
    {!iconAfter && <Icon name={icon} size={18} color={colors.text} />}
    <Text style={styles.pageLinkText}>{label}</Text>
    {iconAfter && <Icon name={icon} size={18} color={colors.text} />}
  </TouchableOpacity>
);

// ─── Screen ──────────────────────────────────────────────────────────────────

const ExpensesScreen = ({ navigation }) => {
  const { user, token } = useAuth();
  const [expenses, setExpenses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [categoryFilter, setCategoryFilter] = useState('All');
  const [dateFilter, setDateFilter] = useState('All');
  const [page, setPage] = useState(1);

  const fetchExpenses = useCallback(
    async (isRefresh = false) => {
      if (isRefresh) setRefreshing(true);
      try {
        const result = await getAllExpensesApi(user.id, token);
        setExpenses(result);
        setPage(1);
      } catch {
        Toast.show({ type: 'error', text1: 'Failed to load expenses' });
      } finally {
        setLoading(false);
        setRefreshing(false);
      }
    },
    [user, token],
  );

  useEffect(() => {
    fetchExpenses();
  }, [fetchExpenses]);

  const filtered = expenses.filter(e => {
    const catMatch =
      categoryFilter === 'All' ||
      e.categoryName?.toLowerCase() === categoryFilter.toLowerCase();
    let dateMatch = true;
    if (dateFilter === 'This Month') dateMatch = isThisMonth(e.expenseDate);
    else if (dateFilter === 'Last Month')
      dateMatch = isLastMonth(e.expenseDate);
    else if (dateFilter === 'This Year') dateMatch = isThisYear(e.expenseDate);
    return catMatch && dateMatch;
  });

  const totalPages = Math.max(1, Math.ceil(filtered.length / PAGE_SIZE));
  const paginated = filtered.slice((page - 1) * PAGE_SIZE, page * PAGE_SIZE);

  // Display-only values derived from the filtered list.
  const total = sumAmounts(filtered);
  const countLabel = `${filtered.length} expense${
    filtered.length === 1 ? '' : 's'
  }`;
  const summary = [
    countLabel,
    periodLabel(dateFilter),
    categoryFilter !== 'All' ? categoryFilter : null,
  ]
    .filter(Boolean)
    .join(' · ');
  const groups = groupByDay(paginated, e => e.expenseDate);

  if (loading) {
    return <LoadingState />;
  }

  return (
    <Screen>
      <ScrollView
        showsVerticalScrollIndicator={false}
        contentContainerStyle={styles.scrollContent}
        refreshControl={
          <RefreshControl
            refreshing={refreshing}
            onRefresh={() => fetchExpenses(true)}
            tintColor={colors.accent}
            colors={[colors.accent]}
            progressBackgroundColor={colors.surface}
          />
        }
      >
        <ScreenHeader eyebrow="Spending" title="Expenses" />

        {/* Total */}
        <View style={styles.summary}>
          <Text style={styles.summaryLabel}>Total spent</Text>
          <Amount value={total} size="display" style={styles.total} />
          <Text style={styles.summaryMeta}>{summary}</Text>
        </View>

        {/* Filters */}
        <FilterBar
          filters={[
            {
              key: 'category',
              label: 'Category',
              value: categoryFilter,
              options: CATEGORIES,
              onChange: cat => {
                setCategoryFilter(cat);
                setPage(1);
              },
            },
            {
              key: 'period',
              label: 'Period',
              value: dateFilter,
              options: DATE_FILTERS,
              onChange: df => {
                setDateFilter(df);
                setPage(1);
              },
            },
          ]}
        />

        {/* Expenses grouped by day */}
        <View style={styles.content}>
          {paginated.length === 0 ? (
            <EmptyState
              title="No expenses found"
              message={
                categoryFilter !== 'All' || dateFilter !== 'All'
                  ? 'Try a different category or period.'
                  : 'Expenses you add will show up here.'
              }
            />
          ) : (
            groups.map(group => (
              <View key={group.key} style={styles.group}>
                <View style={styles.dayHeader}>
                  <Text style={styles.dayLabel}>{group.label}</Text>
                  <Text style={styles.dayTotal}>
                    {formatMoney(sumAmounts(group.items), { sign: 'negative' })}
                  </Text>
                </View>
                {group.items.map((expense, index) => (
                  <ExpenseRow
                    key={expense.id}
                    expense={expense}
                    divider={index > 0}
                  />
                ))}
              </View>
            ))
          )}

          {/* Pagination */}
          {totalPages > 1 && (
            <View style={styles.pagination}>
              <PageLink
                icon="chevronLeft"
                label="Newer"
                onPress={() => setPage(p => Math.max(1, p - 1))}
                disabled={page === 1}
              />
              <Text style={styles.pageInfo}>
                {page} of {totalPages}
              </Text>
              <PageLink
                icon="chevronRight"
                label="Older"
                iconAfter
                onPress={() => setPage(p => Math.min(totalPages, p + 1))}
                disabled={page === totalPages}
              />
            </View>
          )}
        </View>
      </ScrollView>

      <AddButton onPress={() => navigation.navigate('Chat')} />
    </Screen>
  );
};

const styles = StyleSheet.create({
  scrollContent: { paddingBottom: layout.listBottomInset },

  summary: {
    paddingHorizontal: layout.gutter,
    paddingBottom: spacing.xl,
  },
  summaryLabel: { ...type.label, color: colors.textMuted },
  total: { marginTop: spacing.xs },
  summaryMeta: {
    ...type.small,
    color: colors.textSecondary,
    marginTop: spacing.xs,
  },

  content: { paddingHorizontal: layout.gutter },
  group: { marginTop: spacing.xl },
  dayHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'baseline',
    paddingBottom: spacing.xs,
    borderBottomWidth: StyleSheet.hairlineWidth,
    borderBottomColor: colors.hairline,
  },
  dayLabel: { ...type.label, color: colors.textSecondary },
  dayTotal: { ...type.amount, fontSize: 13, color: colors.textMuted },

  pagination: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginTop: spacing.xl,
    paddingTop: spacing.md,
    borderTopWidth: StyleSheet.hairlineWidth,
    borderTopColor: colors.hairline,
  },
  pageLink: { flexDirection: 'row', alignItems: 'center' },
  pageLinkDisabled: { opacity: 0.35 },
  pageLinkText: {
    ...type.bodyStrong,
    color: colors.text,
    marginHorizontal: spacing.xxs,
  },
  pageInfo: { ...type.amount, fontSize: 13, color: colors.textMuted },
});

export default ExpensesScreen;
