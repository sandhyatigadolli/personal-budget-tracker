package com.expensetracker.backend.controller;

import com.expensetracker.backend.model.Goal;
import com.expensetracker.backend.security.CurrentUser;
import com.expensetracker.backend.service.GoalService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/goals")
public class GoalController {

    private final GoalService service;

    public GoalController(GoalService service) {
        this.service = service;
    }

    @PostMapping
    public Goal create(@Valid @RequestBody Goal goal) {
        return service.saveGoal(goal);
    }

    @GetMapping("/user/{userId}")
    public List<Goal> byUser(@PathVariable Long userId) {
        CurrentUser.require(userId);
        return service.getGoalsByUser(userId);
    }

    // Returns an empty body when there is no goal for the period
    @GetMapping("/user/{userId}/period")
    public Goal forPeriod(@PathVariable Long userId,
                          @RequestParam String period,
                          @RequestParam LocalDate startDate) {
        CurrentUser.require(userId);
        return service.getGoal(userId, period, startDate).orElse(null);
    }

    @PutMapping("/{id}")
    public Goal update(@PathVariable Long id, @Valid @RequestBody Goal goal) {
        return service.updateGoal(id, goal);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteGoal(id);
        return "Goal deleted successfully";
    }
}
