package com.financetracker.repository;

import com.financetracker.model.Budget;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class BudgetRepository {

    private final JdbcTemplate jdbcTemplate;

    public BudgetRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Budget> budgetRowMapper = (rs, rowNum) -> {
        Budget b = new Budget();
        b.setId(rs.getLong("id"));
        b.setCategory(rs.getString("category"));
        b.setMonthlyLimit(rs.getBigDecimal("monthly_limit"));
        b.setMonth(rs.getInt("month"));
        b.setYear(rs.getInt("year"));
        return b;
    };

    public List<Budget> findByMonthAndYear(int month, int year) {
        return jdbcTemplate.query(
            "SELECT * FROM budgets WHERE month = ? AND year = ?",
            budgetRowMapper, month, year);
    }

    public Optional<Budget> findByCategoryMonthYear(String category, int month, int year) {
        List<Budget> results = jdbcTemplate.query(
            "SELECT * FROM budgets WHERE category = ? AND month = ? AND year = ?",
            budgetRowMapper, category, month, year);
        return results.stream().findFirst();
    }

    public Long save(Budget budget) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO budgets (category, monthly_limit, month, year) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, budget.getCategory());
            ps.setBigDecimal(2, budget.getMonthlyLimit());
            ps.setInt(3, budget.getMonth());
            ps.setInt(4, budget.getYear());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void update(Budget budget) {
        jdbcTemplate.update(
            "UPDATE budgets SET monthly_limit = ? WHERE id = ?",
            budget.getMonthlyLimit(), budget.getId());
    }

    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM budgets WHERE id = ?", id);
    }
}
