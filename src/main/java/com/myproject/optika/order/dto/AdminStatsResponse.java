package com.myproject.optika.order.dto;

import java.math.BigDecimal;

public record AdminStatsResponse(
        long totalOrders,
        long pendingOrders,
        BigDecimal totalRevenue,
        long totalProducts,
        long totalUsers
) {}
