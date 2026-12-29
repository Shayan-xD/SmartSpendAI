import React, { useEffect, useState, useCallback } from 'react';
import { Text, ScrollView, StyleSheet, RefreshControl } from 'react-native';
import Toast from 'react-native-toast-message';
import { useAuth } from '../context/AuthContext';
import { getDashboardApi } from '../api/dashboard';
import AddButton from '../components/AddButton';
import Amount from '../components/Amount';
import Button from '../components/Button';
import CategoryIcon from '../components/CategoryIcon';
import EmptyState from '../components/EmptyState';
import ErrorState from '../components/ErrorState';
import FadeIn from '../components/FadeIn';
import ListRow from '../components/ListRow';
import MeterRow from '../components/MeterRow';
import Screen from '../components/Screen';
import ScreenHeader from '../components/ScreenHeader';
import Section from '../components/Section';
import Skeleton from '../components/Skeleton';
import SpendBar from '../components/SpendBar';
import Summary from '../components/Summary';
import Badge from '../components/Badge';
import { colors, layout, spacing, type } from '../theme';
import {
  formatMoney,
  formatMonthYear,
  formatShortDate,
  needsDecimals,
  parseLocalDate,
} from '../utils/format';

const TOP_CATEGORIES = 5;

// ─── Display helpers ─────────────────────────────────────────────────────────

const budgetTone = overview => {
  if (overview.exceeded) return 'danger';
  if (Number(overview.percentageUsed) >= 75) return 'warning';
  return 'success';
};

const TransactionRow = ({ item, divider, decimals }) => {
  const isIncome = item.type === 'INCOME';
  const sign = isIncome ? 'positive' : 'negative';
  return (
    <ListRow
      divider={divider}
      leading={
        <CategoryIcon category={isIncome ? 'income' : item.categoryName} />
      }
      title={item.title}
      meta={[
        isIncome ? 'Income' : item.categoryName,
        formatShortDate(item.transactionDate),
      ]
        .filter(Boolean)
        .join(', ')}
      trailing={
        <Amount
          value={item.amount}
          sign={sign}
          decimals={decimals}
          tone={isIncome ? 'income' : 'expense'}
        />
      }
      accessibilityLabel={`${item.title}, ${formatMoney(item.amount, {
        sign,
      })}`}
    />
  );
};

// ─── Screen ──────────────────────────────────────────────────────────────────

const DashboardScreen = ({ navigation }) => {
  const { user, token, logout } = useAuth();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);

  const fetchDashboard = useCallback(
    async (isRefresh = false) => {
      if (isRefresh) setRefreshing(true);
      try {
        const result = await getDashboardApi(user.id, token);
        setData(result);
      } catch (error) {
        Toast.show({ type: 'error', text1: 'Failed to load dashboard' });
      } finally {
        setLoading(false);
        setRefreshing(false);
      }
    },
    [user, token],
  );

  useEffect(() => {
    fetchDashboard();
  }, [fetchDashboard]);

  const {
    financialSummary,
    budgetOverview,
    categorySpending,
    recentTransactions,
  } = data || {};

  const month = formatMonthYear(
    parseLocalDate(financialSummary?.startDate) || new Date(),
  );
  const net = Number(financialSummary?.netSavings ?? 0);
  const firstName = user?.name?.split(' ')[0];

  const categories = [...(categorySpending || [])]
    .sort((a, b) => Number(b.totalAmount) - Number(a.totalAmount))
    .slice(0, TOP_CATEGORIES);
  const largest = Number(categories[0]?.totalAmount) || 0;

  const categoryDecimals = needsDecimals(categories.map(c => c.totalAmount));
  const recentDecimals = needsDecimals(
    (recentTransactions || []).map(t => t.amount),
  );
  const totalsDecimals = needsDecimals([
    financialSummary?.totalIncome,
    financialSummary?.totalExpenses,
  ]);

  const hasBudget = budgetOverview && Number(budgetOverview.totalBudget) > 0;

  const header = (
    <ScreenHeader
      title={firstName ? `Hello, ${firstName}` : 'Hello'}
      subtitle={month}
      right={
        <Button
          title="Log out"
          icon="logout"
          variant="ghost"
          size="sm"
          onPress={logout}
        />
      }
    />
  );

  if (loading) {
    return (
      <Screen tab>
        {header}
        <Skeleton />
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
            onRefresh={() => fetchDashboard(true)}
            tintColor={colors.accent}
            colors={[colors.accent]}
            progressBackgroundColor={colors.surface}
          />
        }
      >
        {header}

        {!data ? (
          <Section>
            <ErrorState
              title="Couldn't load your month"
              onRetry={() => fetchDashboard(true)}
              retrying={refreshing}
            />
          </Section>
        ) : (
          <FadeIn>
            <Summary
              label="Net balance"
              value={net}
              sign={net < 0 ? 'negative' : undefined}
              tone={net < 0 ? 'expense' : 'default'}
            />

            {/* How the balance adds up */}
            <Section>
              <ListRow
                divider={false}
                title="Income"
                trailing={
                  <Amount
                    value={financialSummary?.totalIncome ?? 0}
                    size="lg"
                    tone="income"
                    sign="positive"
                    decimals={totalsDecimals}
                  />
                }
              />
              <ListRow
                title="Spent"
                trailing={
                  <Amount
                    value={financialSummary?.totalExpenses ?? 0}
                    size="lg"
                    tone="expense"
                    sign="negative"
                    decimals={totalsDecimals}
                  />
                }
              />
            </Section>

            {hasBudget && (
              <Section title="Budget this month">
                <MeterRow
                  title={
                    budgetOverview.exceeded ? 'Over budget' : 'Used so far'
                  }
                  badge={
                    <Badge
                      label={`${Number(budgetOverview.percentageUsed).toFixed(
                        0,
                      )}% used`}
                      tone={budgetTone(budgetOverview)}
                    />
                  }
                  value={budgetOverview.totalSpent}
                  total={budgetOverview.totalBudget}
                  aside={`${formatMoney(budgetOverview.remainingAmount)} ${
                    budgetOverview.exceeded ? 'over' : 'left'
                  }`}
                  over={budgetOverview.exceeded}
                  pct={budgetOverview.percentageUsed}
                  tone={budgetTone(budgetOverview)}
                />
              </Section>
            )}

            <Section title="Where it went">
              {categories.length === 0 ? (
                <Text style={styles.quiet}>No spending yet this month.</Text>
              ) : (
                categories.map(c => (
                  <SpendBar
                    key={c.category}
                    label={c.category}
                    amount={c.totalAmount}
                    decimals={categoryDecimals}
                    share={
                      largest > 0 ? (Number(c.totalAmount) / largest) * 100 : 0
                    }
                  />
                ))
              )}
            </Section>

            <Section title="Recent">
              {recentTransactions?.length > 0 ? (
                recentTransactions.map((item, index) => (
                  <TransactionRow
                    key={`${item.type}-${item.id}`}
                    item={item}
                    decimals={recentDecimals}
                    divider={index > 0}
                  />
                ))
              ) : (
                <EmptyState
                  title="Nothing recorded yet"
                  message="Tap Add and tell the assistant what you spent or earned."
                />
              )}
            </Section>
          </FadeIn>
        )}
      </ScrollView>

      <AddButton onPress={() => navigation.navigate('Chat')} />
    </Screen>
  );
};

const styles = StyleSheet.create({
  scrollContent: { paddingBottom: layout.listBottomInset },
  quiet: {
    ...type.body,
    color: colors.textSecondary,
    paddingVertical: spacing.md,
  },
});

export default DashboardScreen;
