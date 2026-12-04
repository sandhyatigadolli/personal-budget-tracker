package com.expensetracker.backend.service;

import com.expensetracker.backend.model.Income;
import com.expensetracker.backend.repository.IncomeRepository;
import com.expensetracker.backend.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class IncomeService {

    private final IncomeRepository repository;

    public IncomeService(IncomeRepository repository) {
        this.repository = repository;
    }

    public List<Income> getIncomesByUser(Long userId) {
        return repository.findByUserId(userId);
    }

    public Income addIncome(Income income) {
        income.setId(null);
        income.setUserId(CurrentUser.id());
        return repository.save(income);
    }

    public Income updateIncome(Long id, Income details) {
        Income income = findOwned(id);
        income.setAmount(details.getAmount());
        income.setIncomeType(details.getIncomeType());
        income.setPeriod(details.getPeriod());
        income.setStartDate(details.getStartDate());
        income.setEndDate(details.getEndDate());
        return repository.save(income);
    }

    public void deleteIncome(Long id) {
        repository.delete(findOwned(id));
    }

    private Income findOwned(Long id) {
        Income income = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Income not found"));
        CurrentUser.require(income.getUserId());
        return income;
    }
}
