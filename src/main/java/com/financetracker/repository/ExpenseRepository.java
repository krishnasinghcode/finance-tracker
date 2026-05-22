package com.financetracker.repository;

import com.financetracker.model.Expense;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ExpenseRepository {

    private final JdbcTemplate jdbcTemplate;

    public ExpenseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Expense> expenseRowMapper = (rs, rowNum) -> {
        Expense e = new Expense();
        e.setId(rs.getLong("id"));
        e.setTitle(rs.getString("title"));
        e.setAmount(rs.getBigDecimal("amount"));
        e.setCategory(rs.getString("category"));
        e.setNote(rs.getString("note"));
        e.setExpenseDate(rs.getDate("expense_date").toLocalDate());
        e.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return e;
    };

    public List<Expense> findAll() {
        return jdbcTemplate.query(
            "SELECT * FROM expenses ORDER BY expense_date DESC", expenseRowMapper);
    }

    public List<Expense> findByMonthAndYear(int month, int year) {
        return jdbcTemplate.query(
            "SELECT * FROM expenses WHERE MONTH(expense_date) = ? AND YEAR(expense_date) = ? " +
            "ORDER BY expense_date DESC",
            expenseRowMapper, month, year);
    }

    public List<Expense> findByCategory(String category) {
        return jdbcTemplate.query(
            "SELECT * FROM expenses WHERE category = ? ORDER BY expense_date DESC",
            expenseRowMapper, category);
    }

    public Optional<Expense> findById(Long id) {
        List<Expense> results = jdbcTemplate.query(
            "SELECT * FROM expenses WHERE id = ?", expenseRowMapper, id);
        return results.stream().findFirst();
    }

    // Aggregation query — total spent per category for a given month/year
    public List<Map<String, Object>> findCategoryTotals(int month, int year) {
        return jdbcTemplate.queryForList(
            "SELECT category, SUM(amount) as total " +
            "FROM expenses " +
            "WHERE MONTH(expense_date) = ? AND YEAR(expense_date) = ? " +
            "GROUP BY category " +
            "ORDER BY total DESC",
            month, year);
    }

    // Total spend for a month
    public java.math.BigDecimal findMonthlyTotal(int month, int year) {
        java.math.BigDecimal result = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(amount), 0) FROM expenses " +
            "WHERE MONTH(expense_date) = ? AND YEAR(expense_date) = ?",
            java.math.BigDecimal.class, month, year);
        return result != null ? result : java.math.BigDecimal.ZERO;
    }

    public Long save(Expense expense) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO expenses (title, amount, category, note, expense_date) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, expense.getTitle());
            ps.setBigDecimal(2, expense.getAmount());
            ps.setString(3, expense.getCategory());
            ps.setString(4, expense.getNote());
            ps.setDate(5, Date.valueOf(expense.getExpenseDate()));
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM expenses WHERE id = ?", id);
    }
}
