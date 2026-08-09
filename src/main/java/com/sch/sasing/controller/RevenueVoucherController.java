package com.sch.sasing.controller;

import com.sch.sasing.entity.Account;
import com.sch.sasing.entity.JournalEntry;
import com.sch.sasing.entity.RevenueVoucher;
import com.sch.sasing.repository.AccountRepository;
import com.sch.sasing.repository.JournalEntryRepository;
import com.sch.sasing.repository.RevenueVoucherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class RevenueVoucherController {

    @Autowired
    private RevenueVoucherRepository voucherRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private JournalEntryRepository journalEntryRepository;

    // جلب قائمة الحسابات الفرعية الإيرادية من شجرة الحسابات
    @GetMapping("/accounts/revenue-subaccounts")
    public ResponseEntity<?> getRevenueSubAccounts() {
        return ResponseEntity.ok(accountRepository.findRevenueSubAccounts());
    }

    // جلب جميع سندات القبض العامة والتشغيلية
    @GetMapping("/revenues/vouchers")
    public ResponseEntity<?> getAllVouchers() {
        try {
            return ResponseEntity.ok(voucherRepository.findAll());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "خطأ في جلب السندات: " + e.getMessage()));
        }
    }

    // حفظ سند قبض إيراد عام جديد مع توليد القيد المحاسبي تلقائياً
   @Autowired
    private com.sch.sasing.repository.AcademicYearRepository academicYearRepository; // تأكد من حقن المستودع إذا لم يكن موجوداً

    @PostMapping("/revenues/vouchers")
    public ResponseEntity<?> createVoucher(@RequestBody Map<String, Object> payload) {
        try {
            System.out.println("====== محاولة حفظ سند جديد ======");
            System.out.println("البيانات المستلمة: " + payload);

            Object accIdObj = payload.get("accountId");
            if (accIdObj == null || accIdObj.toString().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "خطأ: يجب تحديد الحساب المرتبط بالسند!"));
            }

            Long accountId = Long.valueOf(accIdObj.toString());

            Account revenueAccount = accountRepository.findById(accountId)
                    .orElseThrow(() -> new RuntimeException("الحساب غير موجود برقم معرف: " + accountId));

            RevenueVoucher voucher = new RevenueVoucher();
            
            if (payload.get("voucherNumber") != null) {
                voucher.setVoucherNumber(payload.get("voucherNumber").toString());
            } else {
                voucher.setVoucherNumber("REC-" + System.currentTimeMillis());
            }
            
            LocalDate voucherDate = LocalDate.now();
            if (payload.get("date") != null) {
                voucherDate = LocalDate.parse(payload.get("date").toString());
            }
            voucher.setDate(voucherDate);
            
            voucher.setAccount(revenueAccount);
            
            double amountVal = 0.0;
            if (payload.get("amount") != null) {
                amountVal = Double.valueOf(payload.get("amount").toString());
                voucher.setAmount(amountVal);
            }
            BigDecimal amount = BigDecimal.valueOf(amountVal);
            
            String paymentMethod = "CASH";
            if (payload.get("paymentMethod") != null) {
                paymentMethod = payload.get("paymentMethod").toString();
                voucher.setPaymentMethod(paymentMethod);
            }
            
            String payerName = "";
            if (payload.get("payerName") != null) {
                payerName = payload.get("payerName").toString();
                voucher.setPayerName(payerName);
            }
            
            if (payload.get("notes") != null) {
                voucher.setNotes(payload.get("notes").toString());
            }

            // 1. حفظ سند القبض أولاً
            RevenueVoucher savedVoucher = voucherRepository.save(voucher);

            // 2. إنشاء القيد المحاسبي مع ربطه بالسنة الأكاديمية النشطة
            try {
                Long cashOrBankAccountId = paymentMethod.equals("CASH") ? 1L : 2L; 
                Account cashOrBankAccount = accountRepository.findById(cashOrBankAccountId)
                        .orElse(revenueAccount);

                // جلب السنة الأكاديمية النشطة (لتجنب مشكلة الـ null)
                com.sch.sasing.entity.AcademicYear activeYear = academicYearRepository.findByIsActiveTrue()
                        .orElse(null);

                JournalEntry journalEntry = new JournalEntry();
                journalEntry.setAmount(amount);
                journalEntry.setEntryDate(voucherDate.atStartOfDay());
                journalEntry.setDescription("سند قبض عام رقم: " + savedVoucher.getVoucherNumber() + " - " + payerName);
                journalEntry.setTransactionType("REVENUE_VOUCHER");
                journalEntry.setIsActive(true);
                
                journalEntry.setDebitAccount(cashOrBankAccount);
                journalEntry.setCreditAccount(revenueAccount);
                journalEntry.setAcademicYear(activeYear); // ربط السنة الأكاديمية النشطة

                journalEntryRepository.save(journalEntry);
                System.out.println("تم إنشاء وحفظ القيد المحاسبي بنجاح!");
            } catch (Exception ex) {
                System.err.println("خطأ أثناء إنشاء القيد المحاسبي: " + ex.getMessage());
                ex.printStackTrace();
            }

            return ResponseEntity.ok(savedVoucher);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "حدث خطأ في الخادم: " + e.getMessage()));
        }
    }

}