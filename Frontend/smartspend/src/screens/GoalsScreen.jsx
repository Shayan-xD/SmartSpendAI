import React, { useEffect, useState, useCallback } from 'react';
import { ScrollView, StyleSheet, RefreshControl } from 'react-native';
import Toast from 'react-native-toast-message';
import { useAuth } from '../context/AuthContext';
import { getAllSavingGoalsApi } from '../api/savingGoals';
import AddButton from '../components/AddButton';
import Badge from '../components/Badge';
import EmptyState from '../components/EmptyState';
import ErrorState from '../components/ErrorState';
import FadeIn from '../components/FadeIn';
import FilterBar from '../components/FilterBar';
import MeterRow from '../components/MeterRow';
import Screen from '../components/Screen';
import ScreenHeader from '../components/ScreenHeader';
import Section from '../components/Section';
import Skeleton from '../components/Skeleton';
import { colors, layout } from '../theme';
import { formatMoney, formatMonthYear, parseLocalDate } from '../utils/format';

// The list's value until a load succeeds, so a failed load isn't shown as an empty list.
const NOT_LOADED = [];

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

  const done = remaining <= 0;

  return (
    <MeterRow
      divider={divider}
      title={goal.title}
      badge={
        <Badge
          label={done ? 'Completed' : `${shownPct.toFixed(0)}%`}
          tone={done ? 'success' : 'neutral'}
        />
      }
      value={goal.currentAmount}
      total={goal.targetAmount}
      aside={done ? undefined : `${formatMoney(remaining)} left`}
      pct={shownPct}
      tone={done ? 'success' : 'accent'}
      footer={formatDeadline(goal.deadline)}
      accessibilityLabel={`${goal.title}, ${shownPct.toFixed(
        0,
      )}% saved, ${formatMoney(goal.currentAmount)} of ${formatMoney(
        goal.targetAmount,
      )}`}
    />
  );
};

// ─── Screen ──────────────────────────────────────────────────────────────────

const GoalsScreen = ({ navigation }) => {
  const { user, token } = useAuth();
  const [goals, setGoals] = useState(NOT_LOADED);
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

  if (loading || goals === NOT_LOADED) {
    return (
      <Screen tab>
        <ScreenHeader title="Saving goals" />
        {loading ? (
          <Skeleton summary={false} />
        ) : (
          <Section>
            <ErrorState
              title="Couldn't load your goals"
              onRetry={() => fetchGoals(true)}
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
            onRefresh={() => fetchGoals(true)}
            tintColor={colors.accent}
            colors={[colors.accent]}
            progressBackgroundColor={colors.surface}
          />
        }
      >
        <ScreenHeader
          title="Saving goals"
          subtitle={`${goals.length} goal${
            goals.length !== 1 ? 's' : ''
          }, ${completedCount} completed`}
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

        <FadeIn>
          <Section>
            {filtered.length === 0 ? (
              <EmptyState
                icon="target"
                title="No goals found"
                message={
                  filter !== 'All'
                    ? 'Try a different filter.'
                    : 'Tap Add and ask the assistant to create one.'
                }
              />
            ) : (
              filtered.map((goal, index) => (
                <GoalRow key={goal.id} goal={goal} divider={index > 0} />
              ))
            )}
          </Section>
        </FadeIn>
      </ScrollView>

      <AddButton onPress={() => navigation.navigate('Chat')} />
    </Screen>
  );
};

const styles = StyleSheet.create({
  scrollContent: { paddingBottom: layout.listBottomInset },
});

export default GoalsScreen;
