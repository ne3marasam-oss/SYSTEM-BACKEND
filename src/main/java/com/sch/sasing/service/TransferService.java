package com.sch.sasing.service;

import com.sch.sasing.dto.TransferDto;
import com.sch.sasing.entity.AcademicYear;
import com.sch.sasing.entity.Account;
import com.sch.sasing.entity.JournalEntry;
import com.sch.sasing.repository.AccountRepository;
import com.sch.sasing.repository.AcademicYearRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final JournalEntryService journalEntryService;
    private final AcademicYearRepository academicYearRepository;

    public TransferService(AccountRepository accountRepository, 
                           JournalEntryService journalEntryService, 
                           AcademicYearRepository academicYearRepository) {
        this.accountRepository = accountRepository;
        this.journalEntryService = journalEntryService;
        this.academicYearRepository = academicYearRepository;
    }

    @Transactional
    public void transferFunds(TransferDto transferDto) {
        // 1. جلب حساب المصدر وحساب الهدف
        Account fromAccount = accountRepository.findById(transferDto.getFromAccountId())
                .orElseThrow(() -> new RuntimeException("حساب المصدر غير موجود"));
        
        Account toAccount = accountRepository.findById(transferDto.getToAccountId())
                .orElseThrow(() -> new RuntimeException("حساب الهدف غير موجود"));

        // 2. التحقق من الرصيد (منع الصرف إذا كان الرصيد غير كافٍ)
        if (fromAccount.getCurrentBalance().compareTo(transferDto.getAmount()) < 0) {
            throw new RuntimeException("فشل التحويل: الرصيد في " + fromAccount.getAccountName() + 
                                       " غير كافٍ. الرصيد الحالي: " + fromAccount.getCurrentBalance());
        }

        // 3. التحقق من أن المبلغ أكبر من صفر
        if (transferDto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("يجب أن يكون مبلغ التحويل أكبر من صفر");
        }

        // 4. جلب السنة الأكاديمية (الحل الجذري للمشكلة)
        AcademicYear academicYear;
        if (transferDto.getAcademicYearId() != null) {
            // محاولة جلبها بالمعرف إذا أُرسل
            academicYear = academicYearRepository.findById(transferDto.getAcademicYearId())
                    .orElseThrow(() -> new RuntimeException("السنة الأكاديمية المحددة غير موجودة"));
        } else {
            // البحث تلقائياً عن السنة النشطة (Active) لضمان عدم ظهور الخطأ في الواجهة
            academicYear = academicYearRepository.findByIsActiveTrue()
                    .orElseThrow(() -> new RuntimeException("خطأ: لا توجد سنة أكاديمية محددة نشطة في النظام"));
        }

        // 5. إنشاء القيد المحاسبي
        JournalEntry entry = new JournalEntry();
        entry.setAcademicYear(academicYear); 
        entry.setDebitAccount(toAccount);    // مدين (الحساب المستلم)
        entry.setCreditAccount(fromAccount); // دائن (الحساب المصدر)
        entry.setAmount(transferDto.getAmount());
        entry.setEntryDate(LocalDateTime.now());
        entry.setDescription("تحويل أموال: " + transferDto.getDescription());
        entry.setTransactionType("TRANSFER");
        entry.setIsActive(true);

        // حفظ القيد وتحديث الأرصدة تلقائياً
        journalEntryService.createEntry(entry);
    }
}