package com.expensetracker.backend.service;

import com.expensetracker.backend.model.Goal;
import com.expensetracker.backend.repository.ExpenseRepository;
import com.expensetracker.backend.repository.GoalRepository;
import com.expensetracker.backend.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class GoalService {

    private final GoalRepository goals;
    private final ExpenseRepository expenses;

    public GoalService(GoalRepository goals, ExpenseRepository expenses) {
        this.goals = goals;
        this.expenses = expenses;
    }

    public Goal saveGoal(Goal goal) {
        goal.setId(null);
        goal.setUserId(CurrentUser.id());
        checkAboveSpending(goal);
        // A second goal for the same period is rejected by the database unique constraint,
        // which also holds when two requests arrive at the same moment
        return goals.saveAndFlush(goal);
    }

    public Goal updateGoal(Long id, Goal details) {
        Goal goal = findOwned(id);
        details.setUserId(goal.getUserId());
        checkAboveSpending(details);
        goal.setAmount(details.getAmount());
        goal.setPeriod(details.getPeriod());
        goal.setStartDate(details.getStartDate());
        goal.setEndDate(details.getEndDate());
        return goals.saveAndFlush(goal);
    }

    public List<Goal> getGoalsByUser(Long userId) {
        return goals.findByUserId(userId);
    }

    public Optional<Goal> getGoal(Long userId, String period, LocalDate startDate) {
        return goals.findFirstByUserIdAndPeriodAndStartDateOrderByIdDesc(userId, period, startDate);
    }

    public void deleteGoal(Long id) {
        goals.delete(findOwned(id));
    }

    private void checkAboveSpending(Goal goal) {
        double spent = expenses.sumBetween(goal.getUserId(), goal.getStartDate(), goal.getEndDate());
        if (goal.getAmount() <= spent) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Goal amount must be greater than total expenses (" + spent + ")");
        }
    }

    private Goal findOwned(Long id) {
        Goal goal = goals.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Goal not found"));
        CurrentUser.require(goal.getUserId());
        return goal;
    }
}
