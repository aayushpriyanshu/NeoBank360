package com.neobank.repository;

import com.neobank.entity.Budget;
import com.neobank.entity.BudgetCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    boolean existsByUser_IdAndCategoryAndBudgetMonth(Long userId, BudgetCategory category, LocalDate budgetMonth);
    List<Budget> findByUser_IdAndBudgetMonth(Long userId, LocalDate budgetMonth);
}