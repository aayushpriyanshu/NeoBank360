package com.neobank.dto;

import com.neobank.entity.BillStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BillResponse(
        Long id,
        String billerName,
        BigDecimal amount,
        LocalDate dueDate,
        BillStatus status,
        boolean remindMe
) {}