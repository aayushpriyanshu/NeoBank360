package com.neobank.service;

import com.neobank.dto.*;
import com.neobank.entity.Budget;
import com.neobank.repository.BudgetRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BudgetService {
    private final BudgetRepository budgetRepository;
    private final CurrentUserService currentUserService;

    public BudgetService(BudgetRepository budgetRepository, CurrentUserService currentUserService) {
        this.budgetRepository = budgetRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public BudgetResponse create(BudgetRequest request) {
        var user = currentUserService.getCurrentUser();
        YearMonth ym = parseMonth(request.month());

        if (request.limitAmount() == null || request.limitAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Budget limit must be greater than zero");
        }

        boolean exists = budgetRepository.existsByUser_IdAndCategoryAndBudgetMonth(
                user.getId(), request.category(), ym.atDay(1));
        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Budget already exists for this category and month");
        }

        Budget b = new Budget();
        b.setUser(user);
        b.setCategory(request.category());
        b.setBudgetMonth(ym.atDay(1));
        b.setLimitAmount(request.limitAmount());

        b = budgetRepository.save(b);
        return new BudgetResponse(b.getId(), b.getCategory(), b.getBudgetMonth(), b.getLimitAmount());
    }

    @Transactional
    public BudgetSummaryResponse getSummary(Long userId, String month) {
        currentUserService.assertOwner(userId);
        YearMonth ym = parseMonth(month);

        List<BudgetSummaryResponse.Item> items = budgetRepository
                .findByUser_IdAndBudgetMonth(userId, ym.atDay(1))
                .stream()
                .map(b -> {
                    BigDecimal spent = BigDecimal.ZERO; // Plug transaction aggregation here
                    BigDecimal remaining = b.getLimitAmount().subtract(spent);
                    BigDecimal util = b.getLimitAmount().compareTo(BigDecimal.ZERO) == 0
                            ? BigDecimal.ZERO
                            : spent.multiply(BigDecimal.valueOf(100))
                                   .divide(b.getLimitAmount(), 2, RoundingMode.HALF_UP);

                    return new BudgetSummaryResponse.Item(
                            b.getCategory(), b.getLimitAmount(), spent, remaining, util
                    );
                })
                .collect(Collectors.toList());

        return new BudgetSummaryResponse(userId, month, items);
    }

    private YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Month must be in YYYY-MM format");
        }
    }
}