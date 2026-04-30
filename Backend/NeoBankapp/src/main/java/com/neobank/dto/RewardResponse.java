package com.neobank.dto;

import java.time.LocalDateTime;

public record RewardResponse(
        Long userId,
        Integer pointsBalance,
        LocalDateTime lastUpdated
) {}