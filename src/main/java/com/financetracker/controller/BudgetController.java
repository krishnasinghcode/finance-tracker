package com.financetracker.controller;

import com.financetracker.service.BudgetService;
import com.financetracker.service.ExpenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequestMapping("/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    // Show budget management page
    @GetMapping
    public String showBudgets(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            Model model) {

        int currentMonth = month != null ? month : LocalDate.now().getMonthValue();
        int currentYear = year != null ? year : LocalDate.now().getYear();

        model.addAttribute("month", currentMonth);
        model.addAttribute("year", currentYear);
        model.addAttribute("budgets", budgetService.getBudgetsForMonth(currentMonth, currentYear));
        model.addAttribute("categories", ExpenseService.CATEGORIES);
        return "budgets/manage";
    }

    // Set or update a budget
    @PostMapping("/set")
    public String setBudget(
            @RequestParam String category,
            @RequestParam BigDecimal limit,
            @RequestParam int month,
            @RequestParam int year) {
        budgetService.setBudget(category, limit, month, year);
        return "redirect:/budgets?month=" + month + "&year=" + year;
    }

    // Delete a budget
    @PostMapping("/delete/{id}")
    public String deleteBudget(
            @PathVariable Long id,
            @RequestParam int month,
            @RequestParam int year) {
        budgetService.deleteBudget(id);
        return "redirect:/budgets?month=" + month + "&year=" + year;
    }
}
