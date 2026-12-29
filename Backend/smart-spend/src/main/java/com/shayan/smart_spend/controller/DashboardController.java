package com.shayan.smart_spend.controller;

import com.shayan.smart_spend.api.response.DashboardInsightsResponse;
import com.shayan.smart_spend.api.response.DashboardResponse;
import com.shayan.smart_spend.security.CurrentUserId;
import com.shayan.smart_spend.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for dashboard-related operations.
 *
 * <p>Provides endpoints for retrieving aggregated financial
 * information required by the application dashboard.</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Retrieves dashboard information for the authenticated user.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @return dashboard information for the user
     */
    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(
            @CurrentUserId Long userId
    ) {
        return ResponseEntity.ok(
                dashboardService.getDashboard(userId)
        );
    }

    /**
     * Retrieves the figures behind the dashboard's headline numbers and charts.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @return totals, month-on-month changes, six-month history and daily spending
     */
    @GetMapping("/insights")
    public ResponseEntity<DashboardInsightsResponse> getInsights(
            @CurrentUserId Long userId
    ) {
        return ResponseEntity.ok(dashboardService.getInsights(userId));
    }
}
