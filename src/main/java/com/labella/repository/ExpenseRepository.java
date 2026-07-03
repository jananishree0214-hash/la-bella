package com.labella.repository;

import com.labella.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByOrderByDateDesc();
    List<Expense> findTop5ByOrderByDateDesc();
    List<Expense> findByDateBetween(LocalDate from, LocalDate to);

    @Query("SELECT SUM(e.amount) FROM Expense e")
    BigDecimal sumAll();

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.date BETWEEN :from AND :to")
    BigDecimal sumBetween(LocalDate from, LocalDate to);
}
