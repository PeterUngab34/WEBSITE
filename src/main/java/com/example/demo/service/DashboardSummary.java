package com.example.demo.service;

import java.math.BigDecimal;

public record DashboardSummary(
        BigDecimal dailySales,
        long completedOrders,
        long pendingOrders,
        long lowStockItems
) {
}
