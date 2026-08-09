package com.sch.sasing.service;

import com.sch.sasing.entity.Transaction;
import com.sch.sasing.dto.InvoiceRequestDto;
import com.sch.sasing.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
// 1. قمنا بإلغاء @RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    // 2. إضافة المنشئ يدوياً لإصلاح الخط الأحمر فوراً
    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<Transaction> getTransactionsByAcademicYear(Long yearId) {
        return transactionRepository.findByAcademicYearId(yearId);
    }

    public void invoiceTransaction(Long id, InvoiceRequestDto dto) {
        // منطق الفاتورة هنا
    }

    public void voidTransaction(Long id) {
        transactionRepository.deleteById(id);
    }
}