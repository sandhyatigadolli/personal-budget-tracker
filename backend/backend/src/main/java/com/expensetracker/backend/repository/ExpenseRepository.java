package com.expensetracker.backend.repository;

import com.expensetracker.backend.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

// All totals are based on the day the money was spent (e.date). Ranges are inclusive.
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserId(Long userId);

    @Query("""
           SELECT COALESCE(SUM(e.amount), 0)
           FROM Expense e
           WHERE e.userId = :userId AND e.date BETWEEN :start AND :end
           """)
    Double sumBetween(@Param("userId") Long userId,
                      @Param("start") LocalDate start,
                      @Param("end") LocalDate end);

    @Query("""
           SELECT e.date, SUM(e.amount)
           FROM Expense e
           WHERE e.userId = :userId AND e.date BETWEEN :start AND :end
           GROUP BY e.date
           ORDER BY e.date
           """)
    List<Object[]> dailyTotals(@Param("userId") Long userId,
                               @Param("start") LocalDate start,
                               @Param("end") LocalDate end);

    @Query("""
           SELECT e.expenseType, SUM(e.amount)
           FROM Expense e
           WHERE e.userId = :userId AND e.date BETWEEN :start AND :end
           GROUP BY e.expenseType
           ORDER BY SUM(e.amount) DESC
           """)
    List<Object[]> categoryTotals(@Param("userId") Long userId,
                                  @Param("start") LocalDate start,
                                  @Param("end") LocalDate end);
}
