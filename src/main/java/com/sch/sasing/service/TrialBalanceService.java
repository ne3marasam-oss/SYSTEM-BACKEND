package com.sch.sasing.service;

import com.sch.sasing.entity.Account;
import com.sch.sasing.entity.JournalEntry;
import com.sch.sasing.dto.TrialBalanceEntryDTO;
import com.sch.sasing.repository.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class TrialBalanceService {

    private final JournalEntryRepository journalEntryRepository;
    private final AccountRepository accountRepository;

    public TrialBalanceService(JournalEntryRepository journalEntryRepository,
                               AccountRepository accountRepository) {
        this.journalEntryRepository = journalEntryRepository;
        this.accountRepository = accountRepository;
    }

    public List<TrialBalanceEntryDTO> getTrialBalanceData(Long yearId, LocalDate start, LocalDate end) {
        // تحديد الفترة الزمنية بدقة
        LocalDateTime startDateTime = (start != null) ? start.atStartOfDay() : LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime endDateTime = (end != null) ? end.atTime(LocalTime.MAX) : LocalDateTime.now();

        List<Account> accounts = accountRepository.findAll();
        List<TrialBalanceEntryDTO> report = new ArrayList<>();

        for (Account account : accounts) {
            // ✅ الإصلاح هنا: نستخدم الدالة الموحدة searchEntries التي عدلناها في Repository
            // نرسل الـ yearId والتواريخ، ثم سنقوم بفلترة الحساب يدوياً أو تعديل الاستعلام
            // ولكن الأفضل استخدام استعلام يبحث عن حساب محدد ضمن تاريخ
            
            List<JournalEntry> allEntries = journalEntryRepository.searchEntries(yearId, startDateTime, endDateTime);

            BigDecimal totalDebit = BigDecimal.ZERO;
            BigDecimal totalCredit = BigDecimal.ZERO;

            for (JournalEntry entry : allEntries) {
                // فحص إذا كان الحساب الحالي هو المدين في هذا القيد
                if (entry.getDebitAccount() != null && entry.getDebitAccount().getId().equals(account.getId())) {
                    totalDebit = totalDebit.add(entry.getAmount());
                } 
                // فحص إذا كان الحساب الحالي هو الدائن في هذا القيد
                else if (entry.getCreditAccount() != null && entry.getCreditAccount().getId().equals(account.getId())) {
                    totalCredit = totalCredit.add(entry.getAmount());
                }
            }

            // ميزان المراجعة بالأرصدة: الفرق يظهر في الجانب الأكبر
            BigDecimal net = totalDebit.subtract(totalCredit);
            BigDecimal finalDebit = net.compareTo(BigDecimal.ZERO) > 0 ? net : BigDecimal.ZERO;
            BigDecimal finalCredit = net.compareTo(BigDecimal.ZERO) < 0 ? net.abs() : BigDecimal.ZERO;

            // تأكد أن AccountEntity يحتوي على getAccountName() أو getName()
            report.add(new TrialBalanceEntryDTO(
                    account.getAccountCode(),
                    account.getAccountName(), 
                    finalDebit,
                    finalCredit));
        }
        return report;
    }
}