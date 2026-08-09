package com.sch.sasing.controller;

import com.sch.sasing.entity.Account;
import com.sch.sasing.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
// تم حذف @CrossOrigin(origins = "*") من هنا لمنع التعارض مع WebCorsConfig
public class AccountController {

    @Autowired
    private AccountService accountService;

    @GetMapping
    public ResponseEntity<?> getAllAccounts() {
        try {
            // تم التعديل لاستدعاء شجرة الحسابات الجذرية وأطفالها بدلاً من القائمة المسطحة
            return ResponseEntity.ok(accountService.getTreeAccounts());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "خطأ في جلب البيانات: " + e.getMessage()));
        }
    }

    // 🌟 Endpoint جديد لجلب حسابات الصناديق والبنوك فقط لعمليات الصرف والدفع
    @GetMapping("/cash-accounts")
    public ResponseEntity<?> getCashAccounts() {
        try {
            return ResponseEntity.ok(accountService.getCashAndBankAccounts());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "خطأ في جلب حسابات النقدية: " + e.getMessage()));
        }
    }

    // 🌟 Endpoint لإنشاء وتهيئة الحسابات الفرعية للرسوم تلقائياً
    @PostMapping("/init-fee-sub-accounts")
    public ResponseEntity<?> initFeeSubAccounts() {
        try {
            accountService.initializeFeeSubAccounts();
            return ResponseEntity.ok(Map.of("message", "تم إنشاء وربط الحسابات الفرعية للرسوم بنجاح"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "خطأ أثناء إنشاء الحسابات الفرعية: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createAccount(@RequestBody Account account) {
        try {
            String parentCode = null;
            if (account.getParent() != null) {
                parentCode = account.getParent().getAccountCode();
            }

            Account savedAccount = accountService.createAccount(account, parentCode);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedAccount);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("message", "خطأ أثناء الحفظ: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAccount(@PathVariable Long id, @RequestBody Account updatedAccount) {
        try {
            Account account = accountService.updateAccount(id, updatedAccount);
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAccount(@PathVariable Long id) {
        try {
            accountService.deleteAccount(id);
            return ResponseEntity.ok(Map.of("message", "تم حذف الحساب بنجاح"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "حدث خطأ غير متوقع أثناء الحذف: " + e.getMessage()));
        }
    }
}