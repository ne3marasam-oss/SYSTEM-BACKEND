package com.sch.sasing.controller;

import com.sch.sasing.entity.PayrollRecord;
import com.sch.sasing.service.PayrollService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class PayrollController {

    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    /**
     * جلب جميع سجلات الرواتب
     */
    @GetMapping
    public ResponseEntity<?> getAllPayrolls() {
        try {
            List<PayrollRecord> records = payrollService.getAllRecords();
            if (records == null) {
                return ResponseEntity.ok(List.of());
            }
            return ResponseEntity.ok(records);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("خطأ داخلي في السيرفر أثناء جلب الرواتب: " + e.getMessage());
        }
    }

    /**
     * حفظ سجل راتب جديد مع استقبال حساب الدفع وحساب المصروف للقيود المحاسبية
     */
    @PostMapping
    public ResponseEntity<?> savePayroll(
            @RequestBody PayrollRecord payrollRecord,
            @RequestParam Long paidFromAccountId,
            @RequestParam Long salaryExpenseAccountId) {
        try {
            if (payrollRecord == null) {
                return ResponseEntity.badRequest().body("البيانات المرسلة فارغة");
            }
            PayrollRecord savedRecord = payrollService.savePayroll(payrollRecord, paidFromAccountId, salaryExpenseAccountId);
            return new ResponseEntity<>(savedRecord, HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("خطأ في حفظ سجل الراتب: " + e.getMessage());
        }
    }

    /**
     * جلب الرواتب حسب الشهر والسنة
     */
    @GetMapping("/filter")
    public ResponseEntity<List<PayrollRecord>> getByMonthAndYear(
            @RequestParam Integer month,
            @RequestParam Integer year) {
        try {
            List<PayrollRecord> filtered = payrollService.getPayrollByMonthAndYear(month, year);
            return ResponseEntity.ok(filtered != null ? filtered : List.of());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * جلب رواتب موظف معين
     */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<PayrollRecord>> getByEmployee(@PathVariable Long employeeId) {
        try {
            List<PayrollRecord> records = payrollService.getPayrollsByEmployeeId(employeeId);
            return ResponseEntity.ok(records != null ? records : List.of());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * إلغاء وأرشفة سجل راتب (بدلاً من الحذف النهائي لمنع التلاعب المحاسبي)
     */
    @PutMapping("/cancel/{id}")
    public ResponseEntity<?> cancelPayroll(@PathVariable Long id) {
        try {
            payrollService.cancelPayroll(id); // استدعاء دالة الإلغاء في الـ Service
            return ResponseEntity.ok("تم إلغاء السجل المالي وأرشفته بنجاح لضمان النزاهة المحاسبية.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("فشل في إلغاء السجل: " + e.getMessage());
        }
    }

    /**
     * توليد رواتب الشهر تلقائياً مع تمرير الحسابات للقيود
     */
    @PostMapping("/generate")
    public ResponseEntity<?> generatePayroll(
            @RequestParam Integer month, 
            @RequestParam Integer year,
            @RequestParam Long paidFromAccountId,
            @RequestParam Long salaryExpenseAccountId) {
        try {
            return ResponseEntity.ok(payrollService.generateMonthlyPayroll(month, year, paidFromAccountId, salaryExpenseAccountId));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("خطأ أثناء توليد الرواتب: " + e.getMessage());
        }
    }
}