import React from 'react';
import {
  RefreshControl,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { useAuth } from '../context/AuthContext';
import { getDashboardApi, getInsightsApi } from '../api/dashboard';
import AddButton from '../components/AddButton';
import Amount from '../components/Amount';
import Avatar from '../components/Avatar';
import Badge from '../components/Badge';
import CategoryDonut from '../components/charts/CategoryDonut';
import IncomeExpenseBars from '../components/charts/IncomeExpenseBars';
import ProgressRing from '../components/charts/ProgressRing';
import SpendingLine from '../components/charts/SpendingLine';
import CategoryIcon from '../components/CategoryIcon';
import DashboardSkeleton from '../components/DashboardSkeleton';
import Delta from '../components/Delta';
import Divider from '../components/Divider';
import EmptyState from '../components/EmptyState';
import ErrorState from '../components/ErrorState';
import FadeIn from '../components/FadeIn';
import InView, { ScrollReveal, useScrollReveal } from '../components/InView';
import ListRow from '../components/ListRow';
import MeterRow from '../components/MeterRow';
import Screen from '../components/Screen';
import ScreenHeader from '../components/ScreenHeader';
import Section from '../components/Section';
import Summary from '../components/Summary';
import useCountUp from '../hooks/useCountUp';
import useLoad from '../hooks/useLoad';
import { colors, layout, spacing, type } from '../theme';
import {
  formatMoney,
  formatMonthYear,
  formatShortDate,
  monthName,
  needsDecimals,
  parseLocalDate,
} from '../utils/format';

const TOP_GOALS = 4;
const GOAL_RING = 48;

const loadDashboard = async token => {
  const [dashboard, insights] = await Promise.all([
    getDashboardApi(token),
    getInsightsApi(token),
  ]);
  return { ...dashboard, insights };
};

// ─── Display helpers ─────────────────────────────────────────────────────────

const budgetTone = overview => {
  if (overview.exceeded) return 'danger';
  if (Number(overview.percentageUsed) >= 75) return 'warning';
  return 'success';
};

/** Unfinished goals first, closest to done at the top. */
const topGoals = goals =>
  [...goals]
    .sort(
      (a, b) =>
        a.completed - b.completed ||
        Number(b.percentageCompleted) - Number(a.percentageCompleted),
    )
    .slice(0, TOP_GOALS);

const goalNote = goal => {
  if (goal.completed) return `${formatMoney(goal.targetAmount)} saved`;
  const deadline = parseLocalDate(goal.deadline);
  return [
    `${formatMoney(goal.remainingAmount)} to go`,
    deadline &&
      `by ${monthName(deadline.getMonth() + 1)} ${deadline.getFullYear()}`,
  ]
    .filter(Boolean)
    .join(', ');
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

// Income or spending this month, with the change against last month.
const MonthFigure = ({ label, value, tone, children }) => {
  const shown = useCountUp(value);
  return (
    <View style={styles.figure}>
      <Text style={styles.figureLabel}>{label}</Text>
      <Amount value={shown} size="lg" tone={tone} style={styles.figureValue} />
      {children}
    </View>
  );
};

const ThisMonth = ({ insights }) => {
  const { currentMonth, previousMonth } = insights;
  const versus = monthName(previousMonth.month);
  const rate = currentMonth.savingsRate;

  return (
    <Section title="This month" padded>
      <View style={styles.figures}>
        <MonthFigure label="Income" value={currentMonth.income} tone="income">
          <Delta value={insights.incomeChange} versus={versus} />
        </MonthFigure>
        <MonthFigure label="Spent" value={currentMonth.expenses} tone="expense">
          <Delta
            value={insights.expenseChange}
            versus={versus}
            goodWhenUp={false}
          />
        </MonthFigure>
      </View>
      <Divider style={styles.figureDivider} />
      <View style={styles.rate}>
        <View style={styles.figure}>
          <Text style={styles.rateTitle}>Savings rate</Text>
          <Delta
            value={insights.savingsRateChange}
            unit=" points"
            versus={versus}
          />
        </View>
        <Text
          style={[styles.rateValue, Number(rate) < 0 && styles.rateNegative]}
        >
          {rate === null
            ? 'No income yet'
            : `${Math.round(Number(rate))}%`.replace('-', '\u2212')}
        </Text>
      </View>
    </Section>
  );
};

const Quiet = ({ children }) => <Text style={styles.quiet}>{children}</Text>;

// ─── Screen ──────────────────────────────────────────────────────────────────

const DashboardContent = ({ data, navigation }) => {
  const {
    insights,
    budgetOverview,
    categorySpending,
    savingGoals,
    recentTransactions,
  } = data;

  const balance = Number(insights.totalBalance);
  const hasBudget = Number(budgetOverview.totalBudget) > 0;
  const hasHistory = insights.history.some(
    m => Number(m.income) > 0 || Number(m.expenses) > 0,
  );
  const hasDaily =
    insights.dailySpending.length > 0 ||
    insights.previousDailySpending.length > 0;
  const goals = topGoals(savingGoals);
  const recentDecimals = needsDecimals(recentTransactions.map(t => t.amount));

  const summary = (
    <Summary
      label="Total balance"
      value={balance}
      sign={balance < 0 ? 'negative' : undefined}
      tone={balance < 0 ? 'expense' : 'default'}
      meta="Everything you've earned, minus everything you've spent"
    />
  );

  if (!hasHistory && recentTransactions.length === 0 && goals.length === 0) {
    return (
      <FadeIn>
        {summary}
        <Section>
          <EmptyState
            title="Nothing recorded yet"
            message="Tell the assistant what you earned or spent, and your charts will appear here."
            actionLabel="Open the assistant"
            onAction={() => navigation.navigate('Chat')}
          />
        </Section>
      </FadeIn>
    );
  }

  return (
    <FadeIn>
      {summary}
      <ThisMonth insights={insights} />

      {hasBudget && (
        <Section
          title="Budget"
          action={{
            label: 'All budgets',
            onPress: () => navigation.navigate('Budgets'),
          }}
        >
          <MeterRow
            title={budgetOverview.exceeded ? 'Over budget' : 'Used so far'}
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

      <InView>
        {visible => (
          <Section title="Where it went" padded>
            {categorySpending.length > 0 ? (
              <CategoryDonut categories={categorySpending} play={visible} />
            ) : (
              <Quiet>No spending yet this month.</Quiet>
            )}
          </Section>
        )}
      </InView>

      <InView>
        {visible => (
          <Section title="Income and spending" padded>
            {hasHistory ? (
              <IncomeExpenseBars history={insights.history} play={visible} />
            ) : (
              <Quiet>Nothing recorded in the last six months.</Quiet>
            )}
          </Section>
        )}
      </InView>

      <InView>
        {visible => (
          <Section title="Spending so far" padded>
            {hasDaily ? (
              <SpendingLine insights={insights} play={visible} />
            ) : (
              <Quiet>No spending this month or last month.</Quiet>
            )}
          </Section>
        )}
      </InView>

      <InView>
        {visible => (
          <Section
            title="Saving goals"
            action={{
              label: 'All goals',
              onPress: () => navigation.navigate('Goals'),
            }}
          >
            {goals.length > 0 ? (
              goals.map((goal, index) => (
                <ListRow
                  key={goal.goalId}
                  divider={index > 0}
                  leading={
                    <ProgressRing
                      value={goal.percentageCompleted}
                      size={GOAL_RING}
                      play={visible}
                    />
                  }
                  leadingWidth={GOAL_RING}
                  title={goal.title}
                  meta={goalNote(goal)}
                  accessibilityLabel={`${goal.title}, ${Math.floor(
                    Number(goal.percentageCompleted),
                  )}% saved, ${goalNote(goal)}`}
                />
              ))
            ) : (
              <EmptyState
                icon="target"
                title="No goals yet"
                message="Tap Add and tell the assistant what you're saving for."
              />
            )}
          </Section>
        )}
      </InView>

      <Section title="Recent">
        {recentTransactions.length > 0 ? (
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
  );
};

const DashboardScreen = ({ navigation }) => {
  const { user } = useAuth();
  const { data, loading, refreshing, refresh } = useLoad(loadDashboard);
  const { listeners, scrollProps } = useScrollReveal();

  const month = formatMonthYear(
    parseLocalDate(data?.insights.today) || new Date(),
  );
  const firstName = user?.name?.split(' ')[0];

  const header = (
    <ScreenHeader
      title={firstName ? `Hello, ${firstName}` : 'Hello'}
      subtitle={month}
      right={
        <Avatar
          name={user?.name}
          onPress={() => navigation.navigate('Profile')}
          accessibilityLabel="Open your profile"
        />
      }
    />
  );

  if (loading) {
    return (
      <Screen tab>
        {header}
        <DashboardSkeleton />
      </Screen>
    );
  }

  return (
    <Screen tab>
      <ScrollReveal value={listeners}>
        <ScrollView
          {...scrollProps}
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
          {header}
          {data ? (
            <DashboardContent data={data} navigation={navigation} />
          ) : (
            <Section>
              <ErrorState
                title="Couldn't load your month"
                onRetry={refresh}
                retrying={refreshing}
              />
            </Section>
          )}
        </ScrollView>
      </ScrollReveal>

      <AddButton onPress={() => navigation.navigate('Chat')} />
    </Screen>
  );
};

const styles = StyleSheet.create({
  scrollContent: { paddingBottom: layout.listBottomInset },
  figures: { flexDirection: 'row', gap: spacing.md },
  figure: { flex: 1, gap: spacing.xxs },
  figureLabel: { ...type.label, color: colors.textSecondary },
  figureValue: { ...type.figure },
  figureDivider: { marginVertical: spacing.md },
  rate: { flexDirection: 'row', alignItems: 'center', gap: spacing.md },
  rateTitle: { ...type.bodyStrong, color: colors.text },
  rateValue: { ...type.figure, color: colors.text },
  rateNegative: { color: colors.expense },
  quiet: { ...type.body, color: colors.textSecondary },
});

export default DashboardScreen;
