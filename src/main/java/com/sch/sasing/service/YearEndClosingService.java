package com.sch.sasing.service;

import com.sch.sasing.entity.AcademicYear;
import com.sch.sasing.entity.Account;
import com.sch.sasing.entity.JournalEntry;
import com.sch.sasing.dto.ClosingEntryDto;
import com.sch.sasing.repository.AccountRepository;
import com.sch.sasing.repository.AcademicYearRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class YearEndClosingService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AcademicYearRepository academicYearRepository;

    @Autowired
    private JournalEntryService journalEntryService;

    @Transactional
    public void closeYear(ClosingEntryDto closingDto) {
        // 1. البحث عن السنة الدراسية
        AcademicYear year = academicYearRepository.findById(closingDto.getAcademicYearId())
                .orElseThrow(() -> new RuntimeException("السنة الدراسية غير موجودة"));

        if ("CLOSED".equalsIgnoreCase(year.getStatus())) {
            throw new RuntimeException("هذه السنة مغلقة بالفعل.");
        }

        // 2. جلب حسابات الإقفال - تم تغيير findByName لتطابق الـ Repository
        Account incomeSummary = accountRepository.findByName("ملخص الدخل")
                .orElseThrow(() -> new RuntimeException("حساب 'ملخص الدخل' غير معرف في شجرة الحسابات"));

        Account retainedEarnings = accountRepository.findByName("الأرباح المحتجزة")
                .orElseThrow(() -> new RuntimeException("حساب 'الأرباح المحتجزة' غير معرف في شجرة الحسابات"));

        LocalDateTime closingDateTime = (closingDto.getClosingDate() != null)
                ? closingDto.getClosingDate().atStartOfDay()
                : LocalDateTime.now();

        String customDescription = (closingDto.getDescription() != null && !closingDto.getDescription().isEmpty())
                ? closingDto.getDescription()
                : "إقفال نهاية السنة المالية";

        // 3. إقفال حسابات الإيرادات في حساب "ملخص الدخل"
        // التعديل: استبدال findByType بـ findByAccountType
        List<Account> revenues = accountRepository.findByAccountType("REVENUE");
        processClosing(revenues, incomeSummary, true, year, closingDateTime, customDescription);

        // 4. إقفال حسابات المصاريف في حساب "ملخص الدخل"
        // التعديل: استبدال findByType بـ findByAccountType ومنع تكرار تعريف متغير
        // expenses
        List<Account> expenses = accountRepository.findByAccountType("EXPENSE");
        processClosing(expenses, incomeSummary, false, year, closingDateTime, customDescription);

        // 5. نقل صافي الربح أو الخسارة من "ملخص الدخل" إلى "الأرباح المحتجزة"
        transferToRetainedEarnings(incomeSummary, retainedEarnings, year, closingDateTime, customDescription);

        // 6. تحديث حالة السنة إلى مغلقة
        year.setIsActive(false);
        year.setStatus("CLOSED");
        academicYearRepository.save(year);
    }

    private void transferToRetainedEarnings(Account incomeSummary, Account retainedEarnings,
            AcademicYear year, LocalDateTime date, String desc) {
        BigDecimal netBalance = incomeSummary.getCurrentBalance();

        if (netBalance != null && netBalance.compareTo(BigDecimal.ZERO) != 0) {
            String memo = desc + " - نقل صافي النتيجة إلى الأرباح المحتجزة";

            if (netBalance.compareTo(BigDecimal.ZERO) > 0) {
                createClosingEntry(incomeSummary, retainedEarnings, netBalance.abs(), memo, year, date);
            } else {
                createClosingEntry(retainedEarnings, incomeSummary, netBalance.abs(), memo, year, date);
            }
        }
    }

    private void processClosing(List<Account> accounts, Account targetAccount, boolean isRevenue,
            AcademicYear year, LocalDateTime date, String baseDesc) {
        if (accounts == null || accounts.isEmpty())
            return;

        for (Account acc : accounts) {
            BigDecimal balance = acc.getCurrentBalance();
            if (balance != null && balance.compareTo(BigDecimal.ZERO) != 0) {
                // التعديل: استخدام getName() بدلاً من getAccountName() ليتوافق مع الـ Entity
                String fullMemo = baseDesc + " - تصفير حساب: " + acc.getName();

                if (isRevenue) {
                    createClosingEntry(acc, targetAccount, balance.abs(), fullMemo, year, date);
                } else {
                    createClosingEntry(targetAccount, acc, balance.abs(), fullMemo, year, date);
                }
            }
        }
    }

    private void createClosingEntry(Account debitAcc, Account creditAcc, BigDecimal amount,
            String memo, AcademicYear year, LocalDateTime date) {
        JournalEntry entry = new JournalEntry();
        entry.setDebitAccount(debitAcc);
        entry.setCreditAccount(creditAcc);
        entry.setAmount(amount);
        entry.setEntryDate(date);
        entry.setDescription(memo);
        entry.setTransactionType("CLOSING");
        entry.setIsActive(true);
        if (year != null)
            entry.setAcademicYear(year);

        journalEntryService.createEntry(entry);
    }

    public boolean isCurrentYearClosed() {
        try {
            return academicYearRepository.findAll().stream()
                    .anyMatch(year -> "CLOSED".equalsIgnoreCase(year.getStatus()));
        } catch (Exception e) {
            return false;
        }
    }
}