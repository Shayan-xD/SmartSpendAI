package com.shayan.smart_spend.api.response;

import java.util.List;

public record DashboardResponse(
        FinancialSummaryResponse financialSummary,
        BudgetOverviewResponse budgetOverview,
        List<CategorySpendingResponse> categorySpending,
        List<SavingGoalAnalysisResponse> savingGoals,
        List<RecentTransactionResponse> recentTransactions
) {
}