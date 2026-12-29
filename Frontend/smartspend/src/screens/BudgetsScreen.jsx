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
import AddButton from '../components/AddButton';
import Badge from '../components/Badge';
import EmptyState from '../components/EmptyState';
import ErrorState from '../components/ErrorState';
import FadeIn from '../components/FadeIn';
import FilterBar from '../components/FilterBar';
import MeterRow from '../components/MeterRow';
import ProgressBar from '../components/ProgressBar';
import Screen from '../components/Screen';
import ScreenHeader from '../components/ScreenHeader';
import Section from '../components/Section';
import Skeleton from '../components/Skeleton';
import Summary from '../components/Summary';
import { colors, layout, spacing, type } from '../theme';
import { formatMoney } from '../utils/format';

// The list's value until a load succeeds, so a failed load isn't shown as an empty list.
const NOT_LOADED = [];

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

// Status word and tone: sage, then amber, then coral as the budget fills.
const getStatus = pct => {
  if (pct >= 100) return { label: 'Over', tone: 'danger' };
  if (pct >= 75) return { label: 'Close', tone: 'warning' };
  return { label: 'On track', tone: 'success' };
};

// ─── Budget row ──────────────────────────────────────────────────────────────

const BudgetRow = ({ budget, pct, divider }) => {
  const status = getStatus(pct);
  const isOver = pct >= 100;
  const remaining = formatMoney(Math.abs(Number(budget.remainingAmount)));

  return (
    <MeterRow
      divider={divider}
      title={budget.categoryName}
      badge={<Badge label={status.label} tone={status.tone} />}
      value={budget.amountSpent}
      total={budget.monthlyLimit}
      aside={isOver ? `${remaining} over` : `${remaining} left`}
      over={isOver}
      pct={pct}
      tone={status.tone}
      accessibilityLabel={`${budget.categoryName}, ${formatMoney(
        budget.amountSpent,
      )} of ${formatMoney(budget.monthlyLimit)}, ${status.label}`}
    />
  );
};

// ─── Screen ──────────────────────────────────────────────────────────────────

const BudgetsScreen = ({ navigation }) => {
  const { user, token } = useAuth();
  const [budgets, setBudgets] = useState(NOT_LOADED);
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

  if (loading || budgets === NOT_LOADED) {
    return (
      <Screen tab>
        <ScreenHeader title="Budgets" />
        {loading ? (
          <Skeleton />
        ) : (
          <Section>
            <ErrorState
              title="Couldn't load your budgets"
              onRetry={() => fetchBudgets(true)}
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
            onRefresh={() => fetchBudgets(true)}
            tintColor={colors.accent}
            colors={[colors.accent]}
            progressBackgroundColor={colors.surface}
          />
        }
      >
        <ScreenHeader title="Budgets" />
        <Summary
          label={monthFilter !== 'All' ? `Spent in ${monthFilter}` : 'Spent'}
          value={totalSpent}
          tone={overallPct >= 100 ? 'expense' : 'default'}
          meta={`of ${formatMoney(totalBudget)} budgeted`}
        >
          {totalBudget > 0 && (
            <ProgressBar
              value={overallPct}
              tone={overallStatus.tone}
              style={styles.summaryBar}
            />
          )}
        </Summary>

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

        <FadeIn>
          <Section>
            {filtered.length === 0 ? (
              <EmptyState
                icon="wallet"
                title="No budgets found"
                message={
                  monthFilter !== 'All'
                    ? 'Try a different month.'
                    : 'Tap Add and ask the assistant to set one up.'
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
          </Section>

          {filtered.length > 0 && (
            <Section title="In short" padded>
              <View style={styles.insights}>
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
            </Section>
          )}
        </FadeIn>
      </ScrollView>

      <AddButton onPress={() => navigation.navigate('Chat')} />
    </Screen>
  );
};

const styles = StyleSheet.create({
  scrollContent: { paddingBottom: layout.listBottomInset },
  summaryBar: { marginTop: spacing.xs },
  insights: { gap: spacing.xs },
  insightText: { ...type.body, color: colors.textSecondary },
});

export default BudgetsScreen;
