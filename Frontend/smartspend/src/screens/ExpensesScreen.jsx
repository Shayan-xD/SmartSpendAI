import React, { useEffect, useState, useCallback } from 'react';
import {
  View,
  Text,
  ScrollView,
  StyleSheet,
  RefreshControl,
} from 'react-native';
import Toast from 'react-native-toast-message';
import { useAuth } from '../context/AuthContext';
import { getAllExpensesApi } from '../api/expenses';
import AddButton from '../components/AddButton';
import Amount from '../components/Amount';
import Button from '../components/Button';
import CategoryIcon from '../components/CategoryIcon';
import EmptyState from '../components/EmptyState';
import ErrorState from '../components/ErrorState';
import FadeIn from '../components/FadeIn';
import FilterBar from '../components/FilterBar';
import ListRow from '../components/ListRow';
import Screen from '../components/Screen';
import ScreenHeader from '../components/ScreenHeader';
import Section from '../components/Section';
import Skeleton from '../components/Skeleton';
import Summary from '../components/Summary';
import { colors, layout, type } from '../theme';
import {
  formatMoney,
  formatMonthYear,
  formatPaymentMethod,
  groupByDay,
  needsDecimals,
} from '../utils/format';

// The list's value until a load succeeds, so a failed load isn't shown as an empty list.
const NOT_LOADED = [];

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

const ExpenseRow = ({ expense, divider, decimals }) => (
  <ListRow
    divider={divider}
    leading={<CategoryIcon category={expense.categoryName} />}
    title={expense.title}
    meta={[expense.categoryName, formatPaymentMethod(expense.paymentMethod)]
      .filter(Boolean)
      .join(', ')}
    trailing={
      <Amount
        value={expense.amount}
        sign="negative"
        tone="expense"
        decimals={decimals}
      />
    }
    accessibilityLabel={`${expense.title}, ${
      expense.categoryName
    }, ${formatMoney(expense.amount, { sign: 'negative' })}`}
  />
);

// ─── Screen ──────────────────────────────────────────────────────────────────

const ExpensesScreen = ({ navigation }) => {
  const { user, token } = useAuth();
  const [expenses, setExpenses] = useState(NOT_LOADED);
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
    .join(', ');
  const groups = groupByDay(paginated, e => e.expenseDate);

  const decimals = needsDecimals(paginated.map(e => e.amount));

  if (loading || expenses === NOT_LOADED) {
    return (
      <Screen tab>
        <ScreenHeader title="Expenses" />
        {loading ? (
          <Skeleton />
        ) : (
          <Section>
            <ErrorState
              title="Couldn't load your expenses"
              onRetry={() => fetchExpenses(true)}
              retrying={refreshing}
            />
          </Section>
        )}
      </Screen>
    );
  }

  return (
    <Screen tab>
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
        <ScreenHeader title="Expenses" />
        <Summary label="Total spent" value={total} meta={summary} />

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
        <FadeIn>
          {paginated.length === 0 ? (
            <Section>
              <EmptyState
                title="No expenses found"
                message={
                  categoryFilter !== 'All' || dateFilter !== 'All'
                    ? 'Try a different category or period.'
                    : 'Tap Add and tell the assistant what you spent.'
                }
              />
            </Section>
          ) : (
            groups.map(group => (
              <Section
                key={group.key}
                quiet
                title={group.label}
                right={formatMoney(sumAmounts(group.items), {
                  sign: 'negative',
                  decimals,
                })}
              >
                {group.items.map((expense, index) => (
                  <ExpenseRow
                    key={expense.id}
                    expense={expense}
                    decimals={decimals}
                    divider={index > 0}
                  />
                ))}
              </Section>
            ))
          )}
        </FadeIn>

        {totalPages > 1 && (
          <View style={styles.pagination}>
            <Button
              title="Newer"
              icon="chevronLeft"
              variant="secondary"
              size="sm"
              onPress={() => setPage(p => Math.max(1, p - 1))}
              disabled={page === 1}
            />
            <Text style={styles.pageInfo}>
              {page} of {totalPages}
            </Text>
            <Button
              title="Older"
              iconAfter="chevronRight"
              variant="secondary"
              size="sm"
              onPress={() => setPage(p => Math.min(totalPages, p + 1))}
              disabled={page === totalPages}
            />
          </View>
        )}
      </ScrollView>

      <AddButton onPress={() => navigation.navigate('Chat')} />
    </Screen>
  );
};

const styles = StyleSheet.create({
  scrollContent: { paddingBottom: layout.listBottomInset },
  pagination: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: layout.gutter,
  },
  pageInfo: { ...type.amountSm, color: colors.textSecondary },
});

export default ExpensesScreen;
