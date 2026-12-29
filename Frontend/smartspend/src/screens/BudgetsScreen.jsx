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
import { getAllBudgetsApi } from '../api/budgets';
import Screen from '../components/Screen';
import ScreenHeader from '../components/ScreenHeader';
import FilterBar from '../components/FilterBar';
import Amount from '../components/Amount';
import SectionHeader from '../components/SectionHeader';
import ProgressBar from '../components/ProgressBar';
import EmptyState from '../components/EmptyState';
import LoadingState from '../components/LoadingState';
import AddButton from '../components/AddButton';
import { colors, layout, spacing, type } from '../theme';
import { formatMoney } from '../utils/format';

const MONTH_FILTERS = [
  'All',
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

// Plain status word and bar colour: neutral, then amber, then coral as the budget fills.
const getStatus = pct => {
  if (pct >= 100)
    return { label: 'Over', tone: 'expense', color: colors.expense };
  if (pct >= 75)
    return { label: 'Close', tone: 'warning', color: colors.warning };
  return { label: 'On track', tone: 'neutral', color: colors.textSecondary };
};

// ─── Budget row ──────────────────────────────────────────────────────────────

const BudgetRow = ({ budget, pct, divider }) => {
  const status = getStatus(pct);
  const isOver = pct >= 100;
  const remaining = formatMoney(Math.abs(Number(budget.remainingAmount)));

  return (
    <View
      style={[styles.row, divider && styles.divider]}
      accessible
      accessibilityLabel={`${budget.categoryName}, ${formatMoney(
        budget.amountSpent,
      )} of ${formatMoney(budget.monthlyLimit)}, ${status.label}`}
    >
      <View style={styles.rowTop}>
        <Text style={styles.category} numberOfLines={1}>
          {budget.categoryName}
        </Text>
        <Text style={[styles.status, { color: status.color }]}>
          {status.label}
        </Text>
      </View>

      <View style={styles.rowAmounts}>
        <Text style={styles.spent}>
          <Text style={isOver ? styles.overText : styles.spentValue}>
            {formatMoney(budget.amountSpent)}
          </Text>
          <Text style={styles.ofLimit}>
            {'  of '}
            {formatMoney(budget.monthlyLimit)}
          </Text>
        </Text>
        <Text style={[styles.left, isOver && styles.overText]}>
          {isOver ? `${remaining} over` : `${remaining} left`}
        </Text>
      </View>

      <ProgressBar value={pct} tone={status.tone} style={styles.bar} />
    </View>
  );
};

// ─── Screen ──────────────────────────────────────────────────────────────────

const BudgetsScreen = ({ navigation }) => {
  const { user, token } = useAuth();
  const [budgets, setBudgets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [monthFilter, setMonthFilter] = useState('All');

  const fetchBudgets = useCallback(
    async (isRefresh = false) => {
      if (isRefresh) setRefreshing(true);
      try {
        const result = await getAllBudgetsApi(user.id, token);
        setBudgets(result);
      } catch {
        Toast.show({ type: 'error', text1: 'Failed to load budgets' });
      } finally {
        setLoading(false);
        setRefreshing(false);
      }
    },
    [user, token],
  );

  useEffect(() => {
    fetchBudgets();
  }, [fetchBudgets]);

  const filtered = budgets.filter(b => {
    if (monthFilter === 'All') return true;
    const idx = MONTH_FILTERS.indexOf(monthFilter);
    return b.month === idx;
  });

  const totalBudget = filtered.reduce((s, b) => s + Number(b.monthlyLimit), 0);
  const totalSpent = filtered.reduce((s, b) => s + Number(b.amountSpent), 0);

  const highestSpend =
    filtered.length > 0
      ? filtered.reduce((a, b) =>
          Number(a.amountSpent) > Number(b.amountSpent) ? a : b,
        )
      : null;

  const overallPct = totalBudget > 0 ? (totalSpent / totalBudget) * 100 : 0;
  const overallStatus = getStatus(overallPct);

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
            onRefresh={() => fetchBudgets(true)}
            tintColor={colors.accent}
            colors={[colors.accent]}
            progressBackgroundColor={colors.surface}
          />
        }
      >
        <ScreenHeader
          eyebrow={
            monthFilter !== 'All' ? `Limits for ${monthFilter}` : 'Limits'
          }
          title="Budgets"
        />

        {/* Totals */}
        <View style={styles.summary}>
          <Text style={styles.summaryLabel}>Spent</Text>
          <Amount
            value={totalSpent}
            size="display"
            tone={overallPct >= 100 ? 'expense' : 'default'}
            style={styles.summaryValue}
          />
          <Text style={styles.summaryMeta}>
            of {formatMoney(totalBudget)} budgeted
          </Text>
          {totalBudget > 0 && (
            <ProgressBar
              value={overallPct}
              tone={overallStatus.tone}
              style={styles.summaryBar}
            />
          )}
        </View>

        {/* Month filter */}
        <FilterBar
          filters={[
            {
              key: 'month',
              label: 'Month',
              value: monthFilter,
              options: MONTH_FILTERS,
              onChange: setMonthFilter,
            },
          ]}
        />

        <View style={styles.content}>
          {filtered.length === 0 ? (
            <EmptyState
              icon="wallet"
              title="No budgets found"
              message={
                monthFilter !== 'All'
                  ? 'Try a different month.'
                  : 'Ask the assistant to set up a budget.'
              }
            />
          ) : (
            filtered.map((budget, index) => {
              const pct =
                totalBudget > 0
                  ? Math.min(
                      (Number(budget.amountSpent) /
                        Number(budget.monthlyLimit)) *
                        100,
                      125,
                    )
                  : 0;
              return (
                <BudgetRow
                  key={budget.id}
                  budget={budget}
                  pct={pct}
                  divider={index > 0}
                />
              );
            })
          )}

          {/* Insights */}
          {filtered.length > 0 && (
            <View style={styles.insights}>
              <SectionHeader title="In short" />
              {highestSpend && (
                <Text style={styles.insightText}>
                  {highestSpend.categoryName} has the highest spending at{' '}
                  {formatMoney(highestSpend.amountSpent)}.
                </Text>
              )}
              <Text style={styles.insightText}>
                {overallPct >= 100
                  ? `You've exceeded your total budget by ${(
                      overallPct - 100
                    ).toFixed(0)}%.`
                  : overallPct >= 75
                  ? `You've used ${overallPct.toFixed(
                      0,
                    )}% of your total budget. Spend carefully.`
                  : `You're on track. ${(100 - overallPct).toFixed(
                      0,
                    )}% of your budget remains.`}
              </Text>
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
  summaryValue: { marginTop: spacing.xs },
  summaryMeta: {
    ...type.small,
    color: colors.textSecondary,
    marginTop: spacing.xxs,
  },
  summaryBar: { marginTop: spacing.md, maxWidth: 240 },

  content: { paddingHorizontal: layout.gutter, paddingTop: spacing.xs },

  row: { paddingVertical: spacing.lg },
  divider: {
    borderTopWidth: StyleSheet.hairlineWidth,
    borderTopColor: colors.hairline,
  },
  rowTop: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'baseline',
  },
  category: { ...type.heading, color: colors.text, flex: 1 },
  status: { ...type.label, marginLeft: spacing.md },
  rowAmounts: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'baseline',
    marginTop: spacing.xxs,
  },
  spent: { flexShrink: 1 },
  spentValue: { ...type.amount, color: colors.text },
  ofLimit: { ...type.amount, fontSize: 13, color: colors.textMuted },
  left: { ...type.amount, fontSize: 13, color: colors.textSecondary },
  overText: { ...type.amount, color: colors.expense },
  bar: { marginTop: spacing.sm },

  insights: {
    marginTop: spacing.lg,
    paddingTop: spacing.lg,
    borderTopWidth: StyleSheet.hairlineWidth,
    borderTopColor: colors.hairline,
  },
  insightText: {
    ...type.body,
    color: colors.textSecondary,
    marginTop: spacing.xs,
  },
});

export default BudgetsScreen;
