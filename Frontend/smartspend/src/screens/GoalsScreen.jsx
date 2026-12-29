import React, { useState } from 'react';
import {
  RefreshControl,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { getAllSavingGoalsApi } from '../api/savingGoals';
import AddButton from '../components/AddButton';
import Amount from '../components/Amount';
import ProgressRing from '../components/charts/ProgressRing';
import Divider from '../components/Divider';
import EmptyState from '../components/EmptyState';
import ErrorState from '../components/ErrorState';
import FadeIn from '../components/FadeIn';
import FilterBar from '../components/FilterBar';
import Screen from '../components/Screen';
import ScreenHeader from '../components/ScreenHeader';
import Section from '../components/Section';
import Skeleton from '../components/Skeleton';
import useLoad from '../hooks/useLoad';
import { colors, layout, spacing, type } from '../theme';
import { formatMoney, formatMonthYear, parseLocalDate } from '../utils/format';

const RING = 64;

const FILTERS = ['All', 'In Progress', 'Completed'];

const formatDeadline = value => {
  const date = parseLocalDate(value);
  return date ? `by ${formatMonthYear(date)}` : 'no target date';
};

const rank = goal => {
  const pct = Number(goal.completionPercentage) || 0;
  return pct >= 100 ? -1 : pct;
};

// ─── Goal row ────────────────────────────────────────────────────────────────

const GoalRow = ({ goal, divider }) => {
  const pct = Number(goal.completionPercentage) || 0;
  const remaining = Number(goal.targetAmount) - Number(goal.currentAmount);
  const done = remaining <= 0;

  return (
    <View>
      {divider && <Divider style={styles.inset} />}
      <View
        style={styles.row}
        accessible
        accessibilityLabel={`${goal.title}, ${Math.floor(
          pct,
        )}% saved, ${formatMoney(goal.currentAmount)} of ${formatMoney(
          goal.targetAmount,
        )}`}
      >
        <ProgressRing value={pct} size={RING} />
        <View style={styles.text}>
          <Text style={styles.title} numberOfLines={2}>
            {goal.title}
          </Text>
          <Text style={styles.saved}>
            <Amount value={goal.currentAmount} />
            {` of ${formatMoney(goal.targetAmount)}`}
          </Text>
          <Text style={styles.note}>
            {done
              ? 'Completed'
              : `${formatMoney(remaining)} to go, ${formatDeadline(
                  goal.deadline,
                )}`}
          </Text>
        </View>
      </View>
    </View>
  );
};

// ─── Screen ──────────────────────────────────────────────────────────────────

const GoalsScreen = ({ navigation }) => {
  const {
    data,
    loading,
    refreshing,
    refresh: refreshGoals,
  } = useLoad(getAllSavingGoalsApi);
  const [filter, setFilter] = useState('All');
  const goals = data || [];

  // Closest to done first, completed ones last.
  const filtered = goals
    .filter(g => {
      if (filter === 'All') return true;
      if (filter === 'Completed') return Number(g.completionPercentage) >= 100;
      if (filter === 'In Progress') return Number(g.completionPercentage) < 100;
      return true;
    })
    .sort((a, b) => rank(b) - rank(a) || a.id - b.id);

  const completedCount = goals.filter(
    g => Number(g.completionPercentage) >= 100,
  ).length;

  if (loading || !data) {
    return (
      <Screen tab>
        <ScreenHeader title="Saving goals" />
        {loading ? (
          <Skeleton summary={false} />
        ) : (
          <Section>
            <ErrorState
              title="Couldn't load your goals"
              onRetry={refreshGoals}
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
            onRefresh={refreshGoals}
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
  inset: { marginLeft: RING + spacing.md },
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.md,
    paddingVertical: spacing.md,
  },
  text: { flex: 1, gap: spacing.xxs / 2 },
  title: { ...type.bodyStrong, color: colors.text },
  saved: { ...type.amountSm, color: colors.textMuted },
  note: { ...type.small, color: colors.textSecondary },
});

export default GoalsScreen;
