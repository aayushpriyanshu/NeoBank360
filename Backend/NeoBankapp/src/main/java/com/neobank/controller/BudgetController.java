package com.neobank.controller;

import com.neobank.dto.BudgetRequest;
import com.neobank.dto.BudgetResponse;
import com.neobank.dto.BudgetSummaryResponse;
import com.neobank.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {
    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetResponse create(@Valid @RequestBody BudgetRequest request) {
        return budgetService.create(request);
    }

    @GetMapping("/{userId}/{month}")
    public BudgetSummaryResponse summary(@PathVariable Long userId, @PathVariable String month) {
        return budgetService.getSummary(userId, month);
    }
}