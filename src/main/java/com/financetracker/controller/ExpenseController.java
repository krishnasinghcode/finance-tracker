package com.financetracker.controller;

import com.financetracker.service.ExpenseService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    // Show add expense form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("categories", ExpenseService.CATEGORIES);
        model.addAttribute("today", LocalDate.now().toString());
        return "expenses/add";
    }

    // Handle add expense form submit
    @PostMapping("/add")
    public String addExpense(
            @RequestParam String title,
            @RequestParam BigDecimal amount,
            @RequestParam String category,
            @RequestParam(required = false) String note,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expenseDate) {
        expenseService.addExpense(title, amount, category, note, expenseDate);
        return "redirect:/";
    }

    // Delete an expense
    @PostMapping("/delete/{id}")
    public String deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return "redirect:/";
    }
}
