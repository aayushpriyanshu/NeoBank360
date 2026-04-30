package com.neobank.dto;

import com.neobank.entity.BudgetCategory;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetResponse(
        Long id,
        BudgetCategory category,
        LocalDate budgetMonth,
        BigDecimal limitAmount
) {}