package com.expensetracker.backend.controller;

import com.expensetracker.backend.dto.DashboardSummaryDto;
import com.expensetracker.backend.model.Goal;
import com.expensetracker.backend.security.CurrentUser;
import com.expensetracker.backend.service.ExpenseService;
import com.expensetracker.backend.service.GoalService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/summary")
public class SummaryController {

    private final ExpenseService expenseService;
    private final GoalService goalService;

    public SummaryController(ExpenseService expenseService, GoalService goalService) {
        this.expenseService = expenseService;
        this.goalService = goalService;
    }

    @GetMapping
    public DashboardSummaryDto summary(@RequestParam String type) {
        LocalDate today = LocalDate.now();
        LocalDate start;
        LocalDate end;
        String period;

        if (type.equalsIgnoreCase("WEEKLY")) {
            period = "Weekly";
            start = today.with(DayOfWeek.MONDAY);
            end = start.plusDays(6);
        } else if (type.equalsIgnoreCase("MONTHLY")) {
            period = "Monthly";
            start = today.withDayOfMonth(1);
            end = today.withDayOfMonth(today.lengthOfMonth());
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use WEEKLY or MONTHLY");
        }

        Long userId = CurrentUser.id();
        double spent = expenseService.getTotalExpensesForPeriod(userId, start, end);
        double goal = goalService.getGoal(userId, period, start).map(Goal::getAmount).orElse(0.0);

        return new DashboardSummaryDto(spent, goal, goal > 0 && spent > goal,
                period, Math.max(goal - spent, 0));
    }
}
