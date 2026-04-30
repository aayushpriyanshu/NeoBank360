package com.neobank.dto;

import com.neobank.entity.BudgetCategory;
import java.math.BigDecimal;
import java.util.List;

public record BudgetSummaryResponse(
        Long userId,
        String month,
        List<Item> items
) {
    public record Item(
            BudgetCategory category,
            BigDecimal limitAmount,
            BigDecimal spentAmount,
            BigDecimal remainingAmount,
            BigDecimal utilizationPercent
    ) {}
}