package com.sch.sasing.controller;

import com.sch.sasing.dto.InvoiceRequestDto;
import com.sch.sasing.dto.TransactionResponseDto;
import com.sch.sasing.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<List<?>> getAll() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    @GetMapping("/academic-year/{yearId}")
    public ResponseEntity<List<?>> getByYear(@PathVariable Long yearId) {
        return ResponseEntity.ok(transactionService.getTransactionsByAcademicYear(yearId));
    }

    // التعديل هنا: استدعاء الدالة أولاً ثم إرجاع استجابة فارغة بنجاح
    @PostMapping("/{id}/invoice")
    public ResponseEntity<Void> createInvoice(@PathVariable Long id, @RequestBody InvoiceRequestDto dto) {
        transactionService.invoiceTransaction(id, dto); // تنفيذ العملية
        return ResponseEntity.status(HttpStatus.CREATED).build(); // إرجاع حالة 201 بدون محتوى
    }

    // التعديل هنا أيضاً
    @PutMapping("/{id}/void")
    public ResponseEntity<Void> voidTransaction(@PathVariable Long id) {
        transactionService.voidTransaction(id); // تنفيذ العملية
        return ResponseEntity.ok().build(); // إرجاع حالة 200 بدون محتوى
    }
}