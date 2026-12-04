package com.expensetracker.backend.controller;

import com.expensetracker.backend.model.Expense;
import com.expensetracker.backend.security.CurrentUser;
import com.expensetracker.backend.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService service;

    public ExpenseController(ExpenseService service) {
        this.service = service;
    }

    @PostMapping
    public Expense add(@Valid @RequestBody Expense expense) {
        return service.addExpense(expense);
    }

    @GetMapping("/user/{userId}")
    public List<Expense> byUser(@PathVariable Long userId) {
        CurrentUser.require(userId);
        return service.getAllExpensesForUser(userId);
    }

    @GetMapping("/user/{userId}/total")
    public Double total(@PathVariable Long userId,
                        @RequestParam LocalDate startDate,
                        @RequestParam LocalDate endDate) {
        CurrentUser.require(userId);
        return service.getTotalExpensesForPeriod(userId, startDate, endDate);
    }

    @PutMapping("/{id}")
    public Expense update(@PathVariable Long id, @Valid @RequestBody Expense expense) {
        return service.updateExpense(id, expense);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
}
