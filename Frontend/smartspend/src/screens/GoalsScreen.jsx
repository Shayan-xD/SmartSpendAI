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
import { getAllSavingGoalsApi } from '../api/savingGoals';
import Screen from '../components/Screen';
import ScreenHeader from '../components/ScreenHeader';
import FilterBar from '../components/FilterBar';
import ProgressBar from '../components/ProgressBar';
import EmptyState from '../components/EmptyState';
import LoadingState from '../components/LoadingState';
import AddButton from '../components/AddButton';
import Icon from '../components/icons/Icon';
import { colors, layout, spacing, type } from '../theme';
import { formatMoney, formatMonthYear, parseLocalDate } from '../utils/format';

const FILTERS = ['All', 'In Progress', 'Completed'];

const formatDeadline = value => {
  const date = parseLocalDate(value);
  return date ? `By ${formatMonthYear(date)}` : 'No target date';
};

// ─── Goal row ────────────────────────────────────────────────────────────────

const GoalRow = ({ goal, divider }) => {
  const pct = Number(goal.completionPercentage) || 0;
  const shownPct = Math.min(Math.max(pct, 0), 100);
  const remaining = Number(goal.targetAmount) - Number(goal.currentAmount);

  return (
    <View
      style={[styles.row, divider && styles.divider]}
      accessible
      accessibilityLabel={`${goal.title}, ${shownPct.toFixed(
        0,
      )}% saved, ${formatMoney(goal.currentAmount)} of ${formatMoney(
        goal.targetAmount,
      )}`}
    >
      <View style={styles.titleRow}>
        <Text style={styles.goalTitle} numberOfLines={2}>
          {goal.title}
        </Text>
        <Text style={styles.pct}>{shownPct.toFixed(0)}%</Text>
      </View>

      <ProgressBar value={shownPct} tone="income" style={styles.progress} />

      <View style={styles.amountRow}>
        <Text style={styles.saved}>
          {formatMoney(goal.currentAmount)}
          <Text style={styles.ofTarget}>
            {'  of '}
            {formatMoney(goal.targetAmount)}
          </Text>
        </Text>
        {remaining > 0 ? (
          <Text style={styles.remaining}>{formatMoney(remaining)} left</Text>
        ) : (
          <Text style={styles.completed}>Completed</Text>
        )}
      </View>

      <View style={styles.deadline}>
        <Icon name="calendar" size={14} color={colors.textMuted} />
        <Text style={styles.deadlineText}>{formatDeadline(goal.deadline)}</Text>
      </View>
    </View>
  );
};

// ─── Screen ──────────────────────────────────────────────────────────────────

const GoalsScreen = ({ navigation }) => {
  const { user, token } = useAuth();
  const [goals, setGoals] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [filter, setFilter] = useState('All');

  const fetchGoals = useCallback(
    async (isRefresh = false) => {
      if (isRefresh) setRefreshing(true);
      try {
        const result = await getAllSavingGoalsApi(user.id, token);
        setGoals(result);
      } catch {
        Toast.show({ type: 'error', text1: 'Failed to load goals' });
      } finally {
        setLoading(false);
        setRefreshing(false);
      }
    },
    [user, token],
  );

  useEffect(() => {
    fetchGoals();
  }, [fetchGoals]);

  const filtered = goals.filter(g => {
    if (filter === 'All') return true;
    if (filter === 'Completed') return Number(g.completionPercentage) >= 100;
    if (filter === 'In Progress') return Number(g.completionPercentage) < 100;
    return true;
  });

  const completedCount = goals.filter(
    g => Number(g.completionPercentage) >= 100,
  ).length;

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
            onRefresh={() => fetchGoals(true)}
            tintColor={colors.accent}
            colors={[colors.accent]}
            progressBackgroundColor={colors.surface}
          />
        }
      >
        <ScreenHeader
          eyebrow={`${goals.length} goal${
            goals.length !== 1 ? 's' : ''
          } · ${completedCount} completed`}
          title="Saving goals"
        />

        <FilterBar
          filters={[
            {
              key: 'show',
              label: 'Show',
              value: filter,
              options: FILTERS,
              onChange: setFilter,
            },
          ]}
        />

        <View style={styles.content}>
          {filtered.length === 0 ? (
            <EmptyState
              icon="target"
              title="No goals found"
              message={
                filter !== 'All'
                  ? 'Try a different filter.'
                  : 'Ask the assistant to create a saving goal.'
              }
            />
          ) : (
            filtered.map((goal, index) => (
              <GoalRow key={goal.id} goal={goal} divider={index > 0} />
            ))
          )}
        </View>
      </ScrollView>

      <AddButton onPress={() => navigation.navigate('Chat')} />
    </Screen>
  );
};

const styles = StyleSheet.create({
  scrollContent: { paddingBottom: layout.listBottomInset },
  content: { paddingHorizontal: layout.gutter, paddingTop: spacing.xs },

  row: { paddingVertical: spacing.lg },
  divider: {
    borderTopWidth: StyleSheet.hairlineWidth,
    borderTopColor: colors.hairline,
  },
  titleRow: { flexDirection: 'row', alignItems: 'baseline' },
  goalTitle: { ...type.heading, color: colors.text, flex: 1 },
  pct: { ...type.amountLg, color: colors.income, marginLeft: spacing.md },
  progress: { marginTop: spacing.sm },

  amountRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'baseline',
    marginTop: spacing.sm,
  },
  saved: { ...type.amount, color: colors.text, flexShrink: 1 },
  ofTarget: { ...type.amount, fontSize: 13, color: colors.textMuted },
  remaining: { ...type.amount, fontSize: 13, color: colors.textSecondary },
  completed: { ...type.label, color: colors.income },

  deadline: {
    flexDirection: 'row',
    alignItems: 'center',
    marginTop: spacing.xs,
  },
  deadlineText: {
    ...type.small,
    color: colors.textMuted,
    marginLeft: spacing.xs,
  },
});

export default GoalsScreen;
