package com.financetracker.model;

import java.math.BigDecimal;

// Not a DB table — helper object for dashboard display
// Holds aggregated spend vs budget per category
public class CategorySummary {
    private String category;
    private BigDecimal totalSpent;
    private BigDecimal budgetLimit;
    private boolean overBudget;

    public CategorySummary(String category, BigDecimal totalSpent, BigDecimal budgetLimit) {
        this.category = category;
        this.totalSpent = totalSpent;
        this.budgetLimit = budgetLimit;
        // Overspending flag — core business logic
        this.overBudget = budgetLimit != null &&
                          totalSpent.compareTo(budgetLimit) > 0;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getTotalSpent() { return totalSpent; }
    public void setTotalSpent(BigDecimal totalSpent) { this.totalSpent = totalSpent; }

    public BigDecimal getBudgetLimit() { return budgetLimit; }
    public void setBudgetLimit(BigDecimal budgetLimit) { this.budgetLimit = budgetLimit; }

    public boolean isOverBudget() { return overBudget; }
    public void setOverBudget(boolean overBudget) { this.overBudget = overBudget; }

    // Remaining budget — used in UI progress bars
    public BigDecimal getRemaining() {
        if (budgetLimit == null) return null;
        return budgetLimit.subtract(totalSpent);
    }

    // Percentage spent — used in UI progress bars
    public int getPercentageSpent() {
        if (budgetLimit == null || budgetLimit.compareTo(BigDecimal.ZERO) == 0) return 0;
        return totalSpent.multiply(BigDecimal.valueOf(100))
                         .divide(budgetLimit, 0, java.math.RoundingMode.HALF_UP)
                         .intValue();
    }
}
