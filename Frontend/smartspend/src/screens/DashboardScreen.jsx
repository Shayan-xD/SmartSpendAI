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
import { getDashboardApi } from '../api/dashboard';
import Screen from '../components/Screen';
import Wordmark from '../components/Wordmark';
import Amount from '../components/Amount';
import SectionHeader from '../components/SectionHeader';
import ProgressBar from '../components/ProgressBar';
import SpendBar from '../components/SpendBar';
import ListRow from '../components/ListRow';
import CategoryIcon from '../components/CategoryIcon';
import EmptyState from '../components/EmptyState';
import LoadingState from '../components/LoadingState';
import Icon from '../components/icons/Icon';
import { colors, fonts, layout, radii, spacing, type } from '../theme';
import {
  formatMoney,
  formatMonthYear,
  formatShortDate,
  parseLocalDate,
} from '../utils/format';

const TOP_CATEGORIES = 5;

// ─── Display helpers ─────────────────────────────────────────────────────────

const budgetTone = overview => {
  if (overview.exceeded) return 'expense';
  if (Number(overview.percentageUsed) >= 75) return 'warning';
  return 'neutral';
};

const TransactionRow = ({ item, divider }) => {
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
        .join(' · ')}
      trailing={
        <Amount
          value={item.amount}
          sign={sign}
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

  if (loading) {
    return <LoadingState />;
  }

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

  const hasBudget = budgetOverview && Number(budgetOverview.totalBudget) > 0;

  return (
    <Screen>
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
        {/* Top bar */}
        <View style={styles.topBar}>
          <Wordmark />
          <TouchableOpacity
            onPress={logout}
            style={styles.logout}
            hitSlop={spacing.xs}
            accessibilityRole="button"
            accessibilityLabel="Log out"
          >
            <Icon name="logout" size={18} color={colors.textSecondary} />
            <Text style={styles.logoutText}>Log out</Text>
          </TouchableOpacity>
        </View>

        {/* Hero */}
        <View style={styles.hero}>
          {!!firstName && (
            <Text style={styles.greeting}>Hello, {firstName}</Text>
          )}
          <Text style={styles.heroLabel}>Net balance · {month}</Text>
          <Amount
            value={net}
            size="display"
            sign={net < 0 ? 'negative' : undefined}
            tone={net < 0 ? 'expense' : 'default'}
            style={styles.heroAmount}
          />

          <View style={styles.figures}>
            <View style={styles.figure}>
              <Text style={styles.figureLabel}>Income</Text>
              <Amount
                value={financialSummary?.totalIncome ?? 0}
                size="lg"
                tone="income"
              />
            </View>
            <View style={styles.figure}>
              <Text style={styles.figureLabel}>Spent</Text>
              <Amount
                value={financialSummary?.totalExpenses ?? 0}
                size="lg"
                tone="expense"
              />
            </View>
          </View>

          <TouchableOpacity
            style={styles.addButton}
            onPress={() => navigation.navigate('Chat')}
            activeOpacity={0.8}
            accessibilityRole="button"
            accessibilityLabel="Add expense or income with the assistant"
          >
            <Icon
              name="plus"
              size={18}
              color={colors.onAccent}
              strokeWidth={2}
            />
            <Text style={styles.addLabel}>Add</Text>
          </TouchableOpacity>
        </View>

        {!data ? (
          <EmptyState
            icon="wallet"
            title="Couldn't load your month"
            message="Pull down to try again."
            style={styles.section}
          />
        ) : (
          <>
            {/* Budget overview */}
            {hasBudget && (
              <View style={styles.section}>
                <SectionHeader
                  title="Budget this month"
                  right={`${Number(budgetOverview.percentageUsed).toFixed(
                    0,
                  )}% used`}
                />
                <ProgressBar
                  value={budgetOverview.percentageUsed}
                  tone={budgetTone(budgetOverview)}
                  style={styles.budgetBar}
                />
                <Text
                  style={[
                    styles.budgetText,
                    budgetOverview.exceeded && styles.over,
                  ]}
                >
                  {formatMoney(budgetOverview.remainingAmount)}
                  {budgetOverview.exceeded ? ' over a ' : ' left of '}
                  {formatMoney(budgetOverview.totalBudget)}
                  {budgetOverview.exceeded ? ' budget' : ''}
                </Text>
              </View>
            )}

            {/* Top spending categories */}
            <View style={styles.section}>
              <SectionHeader title="Where it went" />
              {categories.length === 0 ? (
                <Text style={styles.quiet}>No spending yet this month.</Text>
              ) : (
                categories.map(c => (
                  <SpendBar
                    key={c.category}
                    label={c.category}
                    amount={c.totalAmount}
                    share={
                      largest > 0 ? (Number(c.totalAmount) / largest) * 100 : 0
                    }
                  />
                ))
              )}
            </View>

            {/* Recent transactions */}
            <View style={styles.section}>
              <SectionHeader title="Recent" />
              {recentTransactions?.length > 0 ? (
                recentTransactions.map((item, index) => (
                  <TransactionRow
                    key={`${item.type}-${item.id}`}
                    item={item}
                    divider={index > 0}
                  />
                ))
              ) : (
                <EmptyState
                  title="Nothing recorded yet"
                  message="Tap Add and tell the assistant what you spent or earned."
                />
              )}
            </View>
          </>
        )}
      </ScrollView>
    </Screen>
  );
};

const styles = StyleSheet.create({
  scrollContent: {
    paddingHorizontal: layout.gutter,
    paddingBottom: spacing.xxl,
  },

  topBar: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingTop: spacing.md,
  },
  logout: { flexDirection: 'row', alignItems: 'center' },
  logoutText: {
    ...type.small,
    color: colors.textSecondary,
    marginLeft: spacing.xs,
  },

  hero: { paddingTop: spacing.xxl, paddingBottom: spacing.xl },
  greeting: {
    ...type.body,
    color: colors.textSecondary,
    marginBottom: spacing.lg,
  },
  heroLabel: { ...type.label, color: colors.textMuted },
  heroAmount: { marginTop: spacing.xs },
  figures: { flexDirection: 'row', marginTop: spacing.lg },
  figure: { marginRight: spacing.xxl },
  figureLabel: {
    ...type.label,
    color: colors.textMuted,
    marginBottom: spacing.xxs,
  },
  addButton: {
    flexDirection: 'row',
    alignItems: 'center',
    alignSelf: 'flex-start',
    height: 44,
    paddingHorizontal: spacing.lg,
    borderRadius: radii.md,
    backgroundColor: colors.accent,
    marginTop: spacing.xl,
  },
  addLabel: {
    fontFamily: fonts.semibold,
    fontSize: 15,
    color: colors.onAccent,
    marginLeft: spacing.xs,
  },

  section: {
    paddingTop: spacing.lg,
    marginTop: spacing.md,
    borderTopWidth: StyleSheet.hairlineWidth,
    borderTopColor: colors.hairline,
  },
  budgetBar: { marginTop: spacing.xs },
  budgetText: {
    ...type.small,
    color: colors.textSecondary,
    marginTop: spacing.sm,
  },
  over: { color: colors.expense },
  quiet: {
    ...type.small,
    color: colors.textMuted,
    paddingVertical: spacing.sm,
  },
});

export default DashboardScreen;
