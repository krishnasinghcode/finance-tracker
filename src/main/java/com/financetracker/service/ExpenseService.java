package com.financetracker.service;

import com.financetracker.model.Expense;
import com.financetracker.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public static final List<String> CATEGORIES =
        Arrays.asList("FOOD", "TRAVEL", "BILLS", "ENTERTAINMENT", "OTHER");

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    public List<Expense> getExpensesByMonth(int month, int year) {
        return expenseRepository.findByMonthAndYear(month, year);
    }

    public Expense getExpenseById(Long id) {
        return expenseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Expense not found with id: " + id));
    }

    public void addExpense(String title, BigDecimal amount, String category,
                           String note, LocalDate date) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (!CATEGORIES.contains(category)) {
            throw new IllegalArgumentException("Invalid category: " + category);
        }
        Expense expense = new Expense();
        expense.setTitle(title.trim());
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setNote(note);
        expense.setExpenseDate(date != null ? date : LocalDate.now());
        expenseRepository.save(expense);
    }

    public void deleteExpense(Long id) {
        expenseRepository.deleteById(id);
    }

    public BigDecimal getMonthlyTotal(int month, int year) {
        return expenseRepository.findMonthlyTotal(month, year);
    }

    public List<Map<String, Object>> getCategoryTotals(int month, int year) {
        return expenseRepository.findCategoryTotals(month, year);
    }
}
