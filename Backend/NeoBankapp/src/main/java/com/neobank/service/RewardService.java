package com.neobank.service;

import com.neobank.dto.RewardResponse;
import com.neobank.entity.Reward;
import com.neobank.repository.RewardRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RewardService {
    private final RewardRepository rewardRepository;
    private final CurrentUserService currentUserService;

    public RewardService(RewardRepository rewardRepository, CurrentUserService currentUserService) {
        this.rewardRepository = rewardRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public RewardResponse getMyReward(Long userId) {
        currentUserService.assertOwner(userId);
        Reward reward = rewardRepository.findByUser_Id(userId).orElseGet(() -> {
            Reward r = new Reward();
            r.setUser(currentUserService.getCurrentUser());
            r.setPointsBalance(0);
            return rewardRepository.save(r);
        });
        return new RewardResponse(userId, reward.getPointsBalance(), reward.getLastUpdated());
    }

    @Transactional
    public void addPoints(Long userId, int delta) {
        Reward reward = rewardRepository.findByUser_Id(userId).orElseGet(() -> {
            Reward r = new Reward();
            r.setUser(currentUserService.getCurrentUser());
            r.setPointsBalance(0);
            return rewardRepository.save(r);
        });

        int next = reward.getPointsBalance() + delta;
        if (next < 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Points balance cannot be negative");
        }
        reward.setPointsBalance(next);
        rewardRepository.save(reward);
    }
}