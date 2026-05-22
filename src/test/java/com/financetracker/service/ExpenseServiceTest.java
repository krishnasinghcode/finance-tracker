package com.financetracker.service;

import com.financetracker.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseService expenseService;

    @Test
    void addExpense_shouldSaveWhenValid() {
        when(expenseRepository.save(any())).thenReturn(1L);

        expenseService.addExpense("Groceries", new BigDecimal("500.00"),
                                  "FOOD", "Weekly shop", LocalDate.now());

        verify(expenseRepository, times(1)).save(any());
    }

    @Test
    void addExpense_shouldThrowWhenTitleEmpty() {
        assertThrows(IllegalArgumentException.class, () ->
            expenseService.addExpense("", new BigDecimal("500.00"),
                                      "FOOD", null, LocalDate.now())
        );
        verify(expenseRepository, never()).save(any());
    }

    @Test
    void addExpense_shouldThrowWhenAmountZero() {
        assertThrows(IllegalArgumentException.class, () ->
            expenseService.addExpense("Groceries", BigDecimal.ZERO,
                                      "FOOD", null, LocalDate.now())
        );
        verify(expenseRepository, never()).save(any());
    }

    @Test
    void addExpense_shouldThrowWhenInvalidCategory() {
        assertThrows(IllegalArgumentException.class, () ->
            expenseService.addExpense("Groceries", new BigDecimal("500.00"),
                                      "INVALID", null, LocalDate.now())
        );
        verify(expenseRepository, never()).save(any());
    }

    @Test
    void deleteExpense_shouldCallRepository() {
        expenseService.deleteExpense(1L);
        verify(expenseRepository, times(1)).deleteById(1L);
    }
}
