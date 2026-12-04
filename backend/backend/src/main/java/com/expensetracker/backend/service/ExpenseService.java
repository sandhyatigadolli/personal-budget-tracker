package com.expensetracker.backend.service;

import com.expensetracker.backend.model.Expense;
import com.expensetracker.backend.repository.ExpenseRepository;
import com.expensetracker.backend.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    public Expense addExpense(Expense expense) {
        expense.setId(null); // a client-supplied id must never overwrite a record
        expense.setUserId(CurrentUser.id());
        if (expense.getDate() == null) {
            expense.setDate(LocalDate.now());
        }
        return repository.save(expense);
    }

    public List<Expense> getAllExpensesForUser(Long userId) {
        return repository.findByUserId(userId);
    }

    public Double getTotalExpensesForPeriod(Long userId, LocalDate start, LocalDate end) {
        return repository.sumBetween(userId, start, end);
    }

    public Expense updateExpense(Long id, Expense details) {
        Expense expense = findOwned(id);
        expense.setAmount(details.getAmount());
        expense.setExpenseType(details.getExpenseType());
        expense.setDescription(details.getDescription());
        expense.setPeriod(details.getPeriod());
        expense.setStartDate(details.getStartDate());
        expense.setEndDate(details.getEndDate());
        if (details.getDate() != null) {
            expense.setDate(details.getDate());
        }
        return repository.save(expense);
    }

    public void deleteExpense(Long id) {
        repository.delete(findOwned(id));
    }

    private Expense findOwned(Long id) {
        Expense expense = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found"));
        CurrentUser.require(expense.getUserId());
        return expense;
    }
}
