import React, { useState } from 'react';
import {
  View,
  Text,
  ScrollView,
  StyleSheet,
  RefreshControl,
} from 'react-native';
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
import useLoad from '../hooks/useLoad';
import { colors, layout, spacing, type } from '../theme';
import { formatMoney, formatMonthYear } from '../utils/format';

// "December 2026" for a budget's month.
const monthOf = budget =>
  formatMonthYear(new Date(budget.year, budget.month - 1, 1));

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
  const { data, loading, refreshing, refresh } = useLoad(getAllBudgetsApi);
  const [monthFilter, setMonthFilter] = useState(null);
  const budgets = data || [];

  // Only months that have budgets, newest first. This month is always offered and shown first.
  const thisMonth = formatMonthYear(new Date());
  const months = [
    ...new Set([
      thisMonth,
      ...[...budgets]
        .sort((x, y) => y.year - x.year || y.month - x.month)
        .map(monthOf),
    ]),
  ];
  const month = months.includes(monthFilter) ? monthFilter : thisMonth;
  const filtered = budgets.filter(b => monthOf(b) === month);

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

  if (loading || !data) {
    return (
      <Screen tab>
        <ScreenHeader title="Budgets" />
        {loading ? (
          <Skeleton />
        ) : (
          <Section>
            <ErrorState
              title="Couldn't load your budgets"
              onRetry={refresh}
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
            onRefresh={refresh}
            tintColor={colors.accent}
            colors={[colors.accent]}
            progressBackgroundColor={colors.surface}
          />
        }
      >
        <ScreenHeader title="Budgets" />
        <Summary
          label={`Spent in ${month}`}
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
              value: month,
              options: months,
              onChange: setMonthFilter,
            },
          ]}
        />

        <FadeIn>
          <Section>
            {filtered.length === 0 ? (
              <EmptyState
                icon="wallet"
                title={`No budgets for ${month}`}
                message="Tap Add and ask the assistant to set one up."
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
