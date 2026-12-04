package com.expensetracker.backend.service;

import com.expensetracker.backend.dto.DashboardSummaryDto;
import com.expensetracker.backend.repository.ExpenseRepository;
import com.expensetracker.backend.repository.GoalRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class DashboardService {

    private final ExpenseRepository expenses;
    private final GoalRepository goals;

    public DashboardService(ExpenseRepository expenses, GoalRepository goals) {
        this.expenses = expenses;
        this.goals = goals;
    }

    public DashboardSummaryDto getSummary(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        DashboardSummaryDto dto = new DashboardSummaryDto(
                expenses.sumBetween(userId, today, today),
                expenses.sumBetween(userId, yesterday, yesterday),
                expenses.sumBetween(userId, today.minusDays(6), today),
                expenses.sumBetween(userId, today.minusDays(29), today),
                expenses.sumBetween(userId, today.withDayOfYear(1), today),
                expenses.sumBetween(userId, LocalDate.of(1970, 1, 1), today));

        dto.setGoalAmount(0.0);
        dto.setTotalExpenses(0.0);
        dto.setRemainingAmount(0.0);
        dto.setOverGoal(false);

        // The most recently created goal, compared with spending inside its own dates
        goals.findFirstByUserIdOrderByIdDesc(userId).ifPresent(goal -> {
            double spent = expenses.sumBetween(userId, goal.getStartDate(), goal.getEndDate());
            dto.setGoalAmount(goal.getAmount());
            dto.setPeriodType(goal.getPeriod());
            dto.setTotalExpenses(spent);
            dto.setRemainingAmount(goal.getAmount() - spent);
            dto.setOverGoal(spent > goal.getAmount());
        });

        return dto;
    }

    public List<Object[]> getDailyChart(Long userId, LocalDate since) {
        return expenses.dailyTotals(userId, since, LocalDate.now());
    }

    public List<Object[]> getCategoryChart(Long userId, LocalDate start, LocalDate end) {
        return expenses.categoryTotals(userId, start, end);
    }

    // Grouped in Java so the query is not tied to MySQL-only date functions
    public List<Object[]> getMonthlyChart(Long userId, LocalDate start, LocalDate end) {
        Map<YearMonth, Double> months = new TreeMap<>();
        for (Object[] row : expenses.dailyTotals(userId, start, end)) {
            months.merge(YearMonth.from((LocalDate) row[0]),
                    ((Number) row[1]).doubleValue(), Double::sum);
        }
        List<Object[]> result = new ArrayList<>();
        months.forEach((month, total) -> result.add(new Object[] { month.toString(), total }));
        return result;
    }
}
