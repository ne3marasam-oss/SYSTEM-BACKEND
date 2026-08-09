package com.sch.sasing.repository;

import com.sch.sasing.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // البحث عن المدفوعات خلال فترة زمنية معينة
    List<Payment> findAllByPaymentDateBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);

    // جلب كافة المدفوعات المرتبطة بسجل رسوم معين (مستخدمة في تحديث الإجمالي)
    List<Payment> findByStudentFeeId(Long studentFeeId);

    // دالة إضافية تدعم البحث عن طريق الربط المباشر بالكائن
    List<Payment> findByStudentFee_Id(Long studentFeeId);

    // حساب مجموع المبالغ المدفوعة لسجل رسوم معين
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.studentFee.id = :studentFeeId")
    BigDecimal sumAmountByStudentFeeId(@Param("studentFeeId") Long studentFeeId);

    /**
     * الدالة الجديدة والمهمة:
     * تقوم بجلب أكبر رقم سند (receipt_number) موجود في قاعدة البيانات.
     * إذا كانت القاعدة فارغة، ستعيد null، وسيتعامل معها الـ Service لتبدأ من 1.
     */
    @Query("SELECT MAX(p.receiptNumber) FROM Payment p")
    Long findMaxReceiptNumber();
}