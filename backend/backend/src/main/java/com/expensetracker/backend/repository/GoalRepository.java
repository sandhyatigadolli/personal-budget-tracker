package com.expensetracker.backend.repository;

import com.expensetracker.backend.model.Goal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GoalRepository extends JpaRepository<Goal, Long> {

    List<Goal> findByUserId(Long userId);

    Optional<Goal> findFirstByUserIdAndPeriodAndStartDateOrderByIdDesc(
            Long userId, String period, LocalDate startDate);

    Optional<Goal> findFirstByUserIdOrderByIdDesc(Long userId);
}
