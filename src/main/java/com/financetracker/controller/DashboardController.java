package com.financetracker.controller;

import com.financetracker.service.BudgetService;
import com.financetracker.service.ExpenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class DashboardController {

    private final ExpenseService expenseService;
    private final BudgetService budgetService;

    public DashboardController(ExpenseService expenseService, BudgetService budgetService) {
        this.expenseService = expenseService;
        this.budgetService = budgetService;
    }

    @GetMapping("/")
    public String dashboard(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            Model model) {

        // Default to current month/year if not provided
        int currentMonth = month != null ? month : LocalDate.now().getMonthValue();
        int currentYear = year != null ? year : LocalDate.now().getYear();

        model.addAttribute("month", currentMonth);
        model.addAttribute("year", currentYear);
        model.addAttribute("monthlyTotal", expenseService.getMonthlyTotal(currentMonth, currentYear));
        model.addAttribute("expenses", expenseService.getExpensesByMonth(currentMonth, currentYear));
        model.addAttribute("categorySummaries", budgetService.getCategorySummaries(currentMonth, currentYear));
        model.addAttribute("overBudgetAlerts", budgetService.getOverBudgetCategories(currentMonth, currentYear));
        model.addAttribute("categories", ExpenseService.CATEGORIES);

        return "dashboard/index";
    }
}
