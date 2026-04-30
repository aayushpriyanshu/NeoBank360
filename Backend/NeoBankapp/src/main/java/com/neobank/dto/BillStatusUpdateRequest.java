package com.neobank.dto;

import com.neobank.entity.BillStatus;
import jakarta.validation.constraints.NotNull;

public record BillStatusUpdateRequest(
        @NotNull BillStatus status
) {}