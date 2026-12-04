package com.expensetracker.backend.controller;

import com.expensetracker.backend.dto.DashboardSummaryDto;
import com.expensetracker.backend.security.CurrentUser;
import com.expensetracker.backend.service.DashboardService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/summary/{userId}")
    public DashboardSummaryDto summary(@PathVariable Long userId) {
        CurrentUser.require(userId);
        return service.getSummary(userId);
    }

    @GetMapping("/daily/{userId}")
    public List<Object[]> daily(@PathVariable Long userId, @RequestParam LocalDate sinceDate) {
        CurrentUser.require(userId);
        return service.getDailyChart(userId, sinceDate);
    }

    @GetMapping("/category/{userId}")
    public List<Object[]> category(@PathVariable Long userId,
                                   @RequestParam LocalDate startDate,
                                   @RequestParam LocalDate endDate) {
        CurrentUser.require(userId);
        return service.getCategoryChart(userId, startDate, endDate);
    }

    @GetMapping({"/monthly/{userId}", "/yearly/{userId}"})
    public List<Object[]> monthly(@PathVariable Long userId,
                                  @RequestParam LocalDate startDate,
                                  @RequestParam LocalDate endDate) {
        CurrentUser.require(userId);
        return service.getMonthlyChart(userId, startDate, endDate);
    }
}
