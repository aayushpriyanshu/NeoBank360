package com.neobank.dto;

import com.neobank.entity.BudgetCategory;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record BudgetRequest(
        @NotNull BudgetCategory category,
        @NotBlank @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$") String month,
        @NotNull @DecimalMin(value = "0.01") BigDecimal limitAmount
) {}