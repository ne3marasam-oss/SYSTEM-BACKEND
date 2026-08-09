package com.sch.sasing.repository;

import com.sch.sasing.entity.PayrollRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollRecordRepository extends JpaRepository<PayrollRecord, Long> {

    // جلب تاريخ رواتب موظف معين
    List<PayrollRecord> findByEmployee_Id(Long employeeId);

    // جلب رواتب شهر محدد لعرضها في جدول الرواتب الشهري
    List<PayrollRecord> findByPayrollMonthAndPayrollYear(Integer month, Integer year);

    // التأكد من عدم تكرار صرف الراتب للموظف في نفس الشهر (البحث التقليدي)
    Optional<PayrollRecord> findByEmployee_IdAndPayrollMonthAndPayrollYear(Long employeeId, Integer month,
            Integer year);

    /**
     * دالة جديدة للتحقق من عدم تكرار الراتب النشط (مع استبعاد السجلات الملغية Canceled)
     */
    @Query("SELECT p FROM PayrollRecord p WHERE p.employee.id = :employeeId AND p.payrollMonth = :month AND p.payrollYear = :year AND (p.paymentStatus != 'Canceled' OR p.paymentStatus IS NULL)")
    Optional<PayrollRecord> findActiveByEmployeeAndMonthAndYear(
        @Param("employeeId") Long employeeId, 
        @Param("month") Integer month, 
        @Param("year") Integer year
    );

    // جلب السجلات بناءً على حالة الدفع (Paid, Pending, Canceled الخ)
    List<PayrollRecord> findByPaymentStatus(String paymentStatus);

    // البحث عن الرواتب خلال فترة زمنية محددة (للتقارير)
    List<PayrollRecord> findByPayrollDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * تحديث حالة سجل الرواتب إلى "ملغى" (Canceled) بدلاً من الحذف النهائي
     * لضمان سلامة التدقيق المالي (Audit Trail)
     */
    @Modifying
    @Transactional
    @Query("UPDATE PayrollRecord p SET p.paymentStatus = 'Canceled' WHERE p.id = :id")
    void cancelPayrollRecordStatus(@Param("id") Long id);

    /**
     * دالة إضافية: حذف جميع رواتب موظف معين (في حال حذف الموظف جذرياً إن رغبتِ)
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM PayrollRecord p WHERE p.employee.id = :employeeId")
    void deleteByEmployeeId(@Param("employeeId") Long employeeId);
}