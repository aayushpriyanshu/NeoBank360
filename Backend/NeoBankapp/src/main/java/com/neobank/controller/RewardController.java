package com.neobank.controller;

import com.neobank.dto.RewardResponse;
import com.neobank.service.RewardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {
    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/{userId}")
    public RewardResponse get(@PathVariable Long userId) {
        return rewardService.getMyReward(userId);
    }
}