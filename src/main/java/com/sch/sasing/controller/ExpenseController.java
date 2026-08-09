package com.sch.sasing.controller;

import com.sch.sasing.entity.Expense;
import com.sch.sasing.service.ExpenseService;
import com.sch.sasing.entity.Account;
import com.sch.sasing.repository.AccountRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "http://localhost:3000")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final AccountRepository accountRepository;

    public ExpenseController(ExpenseService expenseService, AccountRepository accountRepository) {
        this.expenseService = expenseService;
        this.accountRepository = accountRepository;
    }

    @GetMapping
    public ResponseEntity<List<Expense>> getAllExpenses() {
        return ResponseEntity.ok(expenseService.getAllExpenses());
    }

    // دالة واحدة فقط للـ Stats لمنع التعارض
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalNet", expenseService.getTotalNet());
        stats.put("totalCancelled", expenseService.getTotalCancelled());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Expense>> search(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(expenseService.searchExpenses(startDate, endDate));
    }

    @PostMapping
    public ResponseEntity<?> save(@RequestBody Map<String, Object> payload) {
        try {
            Expense expense = new Expense();
            if (payload.get("amount") == null) throw new RuntimeException("المبلغ مطلوب");
            expense.setAmount(new BigDecimal(payload.get("amount").toString()));
            expense.setDescription((String) payload.get("description"));

            // استقبال وتعيين رقم الفاتورة واسم المورد القادمين من الواجهة
            if (payload.get("invoiceNumber") != null) {
                expense.setInvoiceNumber(payload.get("invoiceNumber").toString());
            }
            if (payload.get("vendorName") != null) {
                expense.setVendorName(payload.get("vendorName").toString());
            }

            Long expenseAccId = extractId(payload, "expenseAccountId", "account");
            if (expenseAccId != null) {
                expense.setAccount(accountRepository.findById(expenseAccId).orElse(null));
            }

            Long paidFromId = extractId(payload, "paidFromAccountId", "paymentSource");
            if (paidFromId == null) paidFromId = 16L; 

            return ResponseEntity.ok(expenseService.saveExpense(expense, paidFromId));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelExpense(@PathVariable Long id) {
        try {
            Expense cancelledExpense = expenseService.cancelExpense(id);
            return ResponseEntity.ok(cancelledExpense);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PutMapping("/{id}/reimburse")
    public ResponseEntity<?> reimburseExpense(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> payload) {
        try {
            // استخراج معرف حساب الدفع (صندوق المحاسب/البنك) المرسل من الواجهة، وفي حال عدم إرساله يتم استخدام القيمة الافتراضية
            Long paidFromId = null;
            if (payload != null) {
                paidFromId = extractId(payload, "paidFromAccountId", "paymentSource");
            }
            if (paidFromId == null) {
                paidFromId = 16L; // القيمة الافتراضية لحساب الدفع في حال لم يتم اختياره
            }

            Expense reimbursedExpense = expenseService.reimburseExpense(id, paidFromId);
            return ResponseEntity.ok(reimbursedExpense);
        } catch (Exception e) {
            e.printStackTrace(); 
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("خطأ: " + e.getMessage());
        }
    }

    private Long extractId(Map<String, Object> payload, String directKey, String nestedKey) {
        if (payload.get(directKey) != null) return Long.valueOf(payload.get(directKey).toString());
        if (payload.get(nestedKey) instanceof Map) {
            Map<?, ?> nestedMap = (Map<?, ?>) payload.get(nestedKey);
            if (nestedMap.get("id") != null) return Long.valueOf(nestedMap.get("id").toString());
        }
        return null;
    }
}