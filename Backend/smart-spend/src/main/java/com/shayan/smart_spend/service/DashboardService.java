package com.shayan.smart_spend.service;

import com.shayan.smart_spend.api.response.DashboardResponse;

public interface DashboardService {

    DashboardResponse getDashboard(Long userId);

}