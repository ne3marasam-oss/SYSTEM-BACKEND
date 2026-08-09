package com.sch.sasing.repository;

import com.sch.sasing.entity.AcademicYear;
import com.sch.sasing.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByAcademicYear_Id(Long academicYearId);
    
    // دالة البحث الأساسية بالتاريخ
    List<Expense> findByExpenseDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.status = 'PAID'")
    BigDecimal sumActiveExpenses();

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.status = 'CANCELLED'")
    BigDecimal sumCancelledExpenses();

    // دالة البحث المتقدم المحسنة لتجنب أخطاء الـ Cast
    @Query("SELECT e FROM Expense e WHERE " +
           "(:startDate IS NULL OR e.expenseDate >= :startDate) AND " +
           "(:endDate IS NULL OR e.expenseDate <= :endDate) " +
           "ORDER BY e.expenseDate DESC")
    List<Expense> searchExpenses(
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate);

    List<Expense> findAllByOrderByExpenseDateDesc();
}