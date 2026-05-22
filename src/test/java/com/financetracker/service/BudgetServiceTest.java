package com.financetracker.service;

import com.financetracker.model.Budget;
import com.financetracker.model.CategorySummary;
import com.financetracker.repository.BudgetRepository;
import com.financetracker.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private BudgetService budgetService;

    @Test
    void getCategorySummaries_shouldFlagOverBudgetCategory() {
        // Spent 1800 on FOOD, budget is 1500 → over budget
        Map<String, Object> row = new HashMap<>();
        row.put("category", "FOOD");
        row.put("total", new BigDecimal("1800.00"));

        Budget budget = new Budget(1L, "FOOD", new BigDecimal("1500.00"), 5, 2026);

        when(expenseRepository.findCategoryTotals(5, 2026)).thenReturn(Arrays.asList(row));
        when(budgetRepository.findByMonthAndYear(5, 2026)).thenReturn(Arrays.asList(budget));

        List<CategorySummary> summaries = budgetService.getCategorySummaries(5, 2026);

        assertEquals(1, summaries.size());
        assertTrue(summaries.get(0).isOverBudget());
    }

    @Test
    void getCategorySummaries_shouldNotFlagWhenUnderBudget() {
        // Spent 800 on FOOD, budget is 1500 → not over budget
        Map<String, Object> row = new HashMap<>();
        row.put("category", "FOOD");
        row.put("total", new BigDecimal("800.00"));

        Budget budget = new Budget(1L, "FOOD", new BigDecimal("1500.00"), 5, 2026);

        when(expenseRepository.findCategoryTotals(5, 2026)).thenReturn(Arrays.asList(row));
        when(budgetRepository.findByMonthAndYear(5, 2026)).thenReturn(Arrays.asList(budget));

        List<CategorySummary> summaries = budgetService.getCategorySummaries(5, 2026);

        assertFalse(summaries.get(0).isOverBudget());
    }

    @Test
    void getOverBudgetCategories_shouldReturnOnlyOverBudgetOnes() {
        Map<String, Object> foodRow = new HashMap<>();
        foodRow.put("category", "FOOD");
        foodRow.put("total", new BigDecimal("1800.00")); // over

        Map<String, Object> travelRow = new HashMap<>();
        travelRow.put("category", "TRAVEL");
        travelRow.put("total", new BigDecimal("400.00")); // under

        Budget foodBudget = new Budget(1L, "FOOD", new BigDecimal("1500.00"), 5, 2026);
        Budget travelBudget = new Budget(2L, "TRAVEL", new BigDecimal("700.00"), 5, 2026);

        when(expenseRepository.findCategoryTotals(5, 2026))
            .thenReturn(Arrays.asList(foodRow, travelRow));
        when(budgetRepository.findByMonthAndYear(5, 2026))
            .thenReturn(Arrays.asList(foodBudget, travelBudget));

        List<CategorySummary> overBudget = budgetService.getOverBudgetCategories(5, 2026);

        assertEquals(1, overBudget.size());
        assertEquals("FOOD", overBudget.get(0).getCategory());
    }

    @Test
    void setBudget_shouldThrowWhenLimitIsZero() {
        assertThrows(IllegalArgumentException.class, () ->
            budgetService.setBudget("FOOD", BigDecimal.ZERO, 5, 2026)
        );
        verify(budgetRepository, never()).save(any());
    }

    @Test
    void setBudget_shouldUpdateIfBudgetAlreadyExists() {
        Budget existing = new Budget(1L, "FOOD", new BigDecimal("1000.00"), 5, 2026);
        when(budgetRepository.findByCategoryMonthYear("FOOD", 5, 2026))
            .thenReturn(Optional.of(existing));

        budgetService.setBudget("FOOD", new BigDecimal("2000.00"), 5, 2026);

        verify(budgetRepository, times(1)).update(any());
        verify(budgetRepository, never()).save(any());
    }
}
