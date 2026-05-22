package com.financetracker.service;

import com.financetracker.model.Budget;
import com.financetracker.model.CategorySummary;
import com.financetracker.repository.BudgetRepository;
import com.financetracker.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;

    public BudgetService(BudgetRepository budgetRepository,
                         ExpenseRepository expenseRepository) {
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
    }

    public List<Budget> getBudgetsForMonth(int month, int year) {
        return budgetRepository.findByMonthAndYear(month, year);
    }

    public void setBudget(String category, BigDecimal limit, int month, int year) {
        if (limit == null || limit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Budget limit must be greater than zero");
        }
        Optional<Budget> existing = budgetRepository.findByCategoryMonthYear(category, month, year);
        if (existing.isPresent()) {
            // Update existing budget
            Budget budget = existing.get();
            budget.setMonthlyLimit(limit);
            budgetRepository.update(budget);
        } else {
            // Create new budget
            Budget budget = new Budget();
            budget.setCategory(category);
            budget.setMonthlyLimit(limit);
            budget.setMonth(month);
            budget.setYear(year);
            budgetRepository.save(budget);
        }
    }

    public void deleteBudget(Long id) {
        budgetRepository.deleteById(id);
    }

    // Core method — builds CategorySummary list with spend vs budget
    // This is what drives the overspending alerts on the dashboard
    public List<CategorySummary> getCategorySummaries(int month, int year) {
        // Get actual spend per category from DB (aggregation query)
        List<Map<String, Object>> categoryTotals =
            expenseRepository.findCategoryTotals(month, year);

        // Get all budgets set for this month
        List<Budget> budgets = budgetRepository.findByMonthAndYear(month, year);

        List<CategorySummary> summaries = new ArrayList<>();

        for (Map<String, Object> row : categoryTotals) {
            String category = (String) row.get("category");
            BigDecimal totalSpent = (BigDecimal) row.get("total");

            // Find matching budget for this category if exists
            BigDecimal budgetLimit = budgets.stream()
                .filter(b -> b.getCategory().equals(category))
                .map(Budget::getMonthlyLimit)
                .findFirst()
                .orElse(null);

            summaries.add(new CategorySummary(category, totalSpent, budgetLimit));
        }

        return summaries;
    }

    // Returns only categories that are over budget — used for alert banner
    public List<CategorySummary> getOverBudgetCategories(int month, int year) {
        return getCategorySummaries(month, year).stream()
            .filter(CategorySummary::isOverBudget)
            .collect(java.util.stream.Collectors.toList());
    }
}
