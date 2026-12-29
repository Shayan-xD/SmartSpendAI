package com.shayan.smart_spend.service;

import com.shayan.smart_spend.api.response.DashboardInsightsResponse;
import com.shayan.smart_spend.api.response.DashboardResponse;

public interface DashboardService {

    DashboardResponse getDashboard(Long userId);

    /**
     * Retrieves the totals, month-on-month changes and history behind the dashboard charts.
     *
     * @param userId unique identifier of the user
     * @return dashboard insights for the user
     */
    DashboardInsightsResponse getInsights(Long userId);
}
