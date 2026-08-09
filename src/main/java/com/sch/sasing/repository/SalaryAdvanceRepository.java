package com.sch.sasing.repository;

import com.sch.sasing.entity.SalaryAdvance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface SalaryAdvanceRepository extends JpaRepository<SalaryAdvance, Long> {

    // هذه هي الدالة التي كان يفتقدها الـ Service
    List<SalaryAdvance> findByEmployeeIdAndDeductionMonthAndDeductionYear(Long employeeId, Integer month, Integer year);

    // استعلام مجموع السلف (تأكد من استخدامه s.employeeId)
    @Query("SELECT SUM(s.amount) FROM SalaryAdvance s WHERE s.employeeId = :employeeId " +
           "AND s.deductionMonth = :month AND s.deductionYear = :year")
    BigDecimal sumAmountByEmployeeIdAndDeductionMonth(
            @Param("employeeId") Long employeeId, 
            @Param("month") Integer month, 
            @Param("year") Integer year);

    List<SalaryAdvance> findByEmployeeId(Long employeeId);
}