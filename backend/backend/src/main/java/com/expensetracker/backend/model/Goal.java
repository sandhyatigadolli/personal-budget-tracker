package com.expensetracker.backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;



@Entity
@Table(name = "goals", uniqueConstraints = @UniqueConstraint(
        name = "uk_goal_user_period_start",
        columnNames = {"user_id", "period", "start_date"}))
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false)
    @jakarta.validation.constraints.NotNull
    @jakarta.validation.constraints.Positive
    private Double amount;

    @Column(nullable = false)
    @jakarta.validation.constraints.NotBlank
    private String period;      

    @Column(name = "start_date", nullable = false)
    @jakarta.validation.constraints.NotNull
    private LocalDate startDate;

    @Column(nullable = false)
    @jakarta.validation.constraints.NotNull
    private LocalDate endDate;   

    // --- getters/setters ---
    public Long getId() {
    return id;
}

public void setId(Long id) {
    this.id = id;
}
   public Long getUserId() { return userId; }
public void setUserId(Long userId) { this.userId = userId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
