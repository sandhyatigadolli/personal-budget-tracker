package com.expensetracker.backend.controller;

import com.expensetracker.backend.model.Income;
import com.expensetracker.backend.security.CurrentUser;
import com.expensetracker.backend.service.IncomeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incomes")
public class IncomeController {

    private final IncomeService service;

    public IncomeController(IncomeService service) {
        this.service = service;
    }

    @GetMapping("/user/{userId}")
    public List<Income> byUser(@PathVariable Long userId) {
        CurrentUser.require(userId);
        return service.getIncomesByUser(userId);
    }

    @PostMapping
    public Income add(@Valid @RequestBody Income income) {
        return service.addIncome(income);
    }

    @PutMapping("/{id}")
    public Income update(@PathVariable Long id, @Valid @RequestBody Income income) {
        return service.updateIncome(id, income);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteIncome(id);
        return "Income deleted successfully";
    }
}
