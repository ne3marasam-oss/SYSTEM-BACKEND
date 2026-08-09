package com.sch.sasing.controller;

import com.sch.sasing.dto.FinancialSummaryReportDTO;
import com.sch.sasing.repository.ExpenseRepository;
import com.sch.sasing.repository.PaymentRepository;
import com.sch.sasing.entity.Payment;
import com.sch.sasing.entity.Expense;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final PaymentRepository paymentRepository;
    private final ExpenseRepository expenseRepository;

    public ReportController(PaymentRepository paymentRepository, ExpenseRepository expenseRepository) {
        this.paymentRepository = paymentRepository;
        this.expenseRepository = expenseRepository;
    }

    @GetMapping("/financial-summary")
    public ResponseEntity<FinancialSummaryReportDTO> getSummary(
            @RequestParam LocalDate startDate, 
            @RequestParam LocalDate endDate) {
        
        // الآن سيختفي الخط الأحمر لأننا عرفنا الدالة بالأسفل
        return ResponseEntity.ok(generateFinancialSummary(startDate, endDate));
    }

    // --- إضافة الدالة المفقودة لإزالة الخطأ ---
    // التعديل داخل دالة generateFinancialSummary
private FinancialSummaryReportDTO generateFinancialSummary(LocalDate startDate, LocalDate endDate) {
    
    // 1. تحويل التاريخ من LocalDate إلى LocalDateTime ليتوافق مع الـ Repository
    java.time.LocalDateTime startDateTime = startDate.atStartOfDay();
    java.time.LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

    BigDecimal totalIncome = paymentRepository.findAllByPaymentDateBetween(startDateTime, endDateTime)
            .stream()
            .map(Payment::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    // 2. استخدام الدالة الصحيحة من المستودع مع التواريخ المحولة
    BigDecimal totalExpenses = expenseRepository.findByExpenseDateBetween(startDateTime, endDateTime)
            .stream()
            .map(Expense::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    // بقية الكود...
    FinancialSummaryReportDTO report = new FinancialSummaryReportDTO();
    report.setTotalIncome(totalIncome);
    report.setTotalExpenses(totalExpenses);
    report.setNetBalance(totalIncome.subtract(totalExpenses));
    report.setStartDate(startDate);
    report.setEndDate(endDate);

    return report;
}
}