package com.sch.sasing.service;

import com.sch.sasing.entity.JournalEntry;
import com.sch.sasing.entity.Account;
import com.sch.sasing.dto.JournalEntryDto;
import com.sch.sasing.dto.GeneralLedgerEntryDto;
import com.sch.sasing.repository.JournalEntryRepository;
import com.sch.sasing.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class JournalEntryService {

    private final JournalEntryRepository journalEntryRepository;
    private final AccountRepository accountRepository;

    public JournalEntryService(JournalEntryRepository journalEntryRepository, AccountRepository accountRepository) {
        this.journalEntryRepository = journalEntryRepository;
        this.accountRepository = accountRepository;
    }

    /**
     * ✅ البحث المتقدم مع فلترة السنة والتاريخ
     */
    public List<JournalEntry> searchEntries(Long academicYearId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = (startDate != null) ? startDate.atStartOfDay() : null;
        LocalDateTime endDateTime = (endDate != null) ? endDate.atTime(LocalTime.MAX) : null;

        return journalEntryRepository.searchEntries(academicYearId, startDateTime, endDateTime);
    }

    /**
     * ✅ استخراج تقرير دفتر الأستاذ العام
     * تم تعديل المنطق ليتوافق مع وجود حساب مدين ودائن في نفس سجل القيد
     */
    public List<GeneralLedgerEntryDto> getGeneralLedgerReport(Long accountId) {
        // جلب الحركات مرتبة من الأقدم للأحدث ASC لحساب الرصيد التراكمي بدقة
        List<JournalEntry> entries = journalEntryRepository.findByAccountId(accountId);

        List<GeneralLedgerEntryDto> report = new ArrayList<>();
        BigDecimal runningBalance = BigDecimal.ZERO;

        for (JournalEntry entry : entries) {
            GeneralLedgerEntryDto dto = new GeneralLedgerEntryDto();
            dto.setEntryDate(entry.getEntryDate());
            dto.setDescription(entry.getDescription());

            // إذا كان الحساب المختار هو الطرف المدين
            if (entry.getDebitAccount() != null && entry.getDebitAccount().getId().equals(accountId)) {
                dto.setDebit(entry.getAmount());
                dto.setCredit(BigDecimal.ZERO);
                if (entry.getCreditAccount() != null) {
                    dto.setOppositeAccountName(entry.getCreditAccount().getAccountName());
                }
                runningBalance = runningBalance.add(entry.getAmount());
            } 
            // إذا كان الحساب المختار هو الطرف الدائن
            else if (entry.getCreditAccount() != null && entry.getCreditAccount().getId().equals(accountId)) {
                dto.setCredit(entry.getAmount());
                dto.setDebit(BigDecimal.ZERO);
                if (entry.getDebitAccount() != null) {
                    dto.setOppositeAccountName(entry.getDebitAccount().getAccountName());
                }
                runningBalance = runningBalance.subtract(entry.getAmount());
            }

            dto.setBalance(runningBalance);
            report.add(dto);
        }

        // ملاحظة: لا نستخدم reverse هنا لأن دفتر الأستاذ يجب أن يُقرأ من القديم إلى الجديد لمتابعة الرصيد
        return report;
    }

    /**
     * ✅ إنشاء قيد يدوي وتحديث أرصدة الحسابات فوراً
     */
    @Transactional
    public void createEntry(JournalEntry entry) {
        if (entry.getEntryDate() == null) {
            entry.setEntryDate(LocalDateTime.now());
        }

        Account debitAcc = accountRepository.findById(entry.getDebitAccount().getId())
                .orElseThrow(() -> new RuntimeException("حساب المدين غير موجود"));
        Account creditAcc = accountRepository.findById(entry.getCreditAccount().getId())
                .orElseThrow(() -> new RuntimeException("حساب الدائن غير موجود"));

        // تحديث رصيد المدين (زيادة)
        BigDecimal oldDebitBalance = debitAcc.getCurrentBalance() != null ? debitAcc.getCurrentBalance() : BigDecimal.ZERO;
        debitAcc.setCurrentBalance(oldDebitBalance.add(entry.getAmount()));

        // تحديث رصيد الدائن (نقصان)
        BigDecimal oldCreditBalance = creditAcc.getCurrentBalance() != null ? creditAcc.getCurrentBalance() : BigDecimal.ZERO;
        creditAcc.setCurrentBalance(oldCreditBalance.subtract(entry.getAmount()));

        accountRepository.save(debitAcc);
        accountRepository.save(creditAcc);
        journalEntryRepository.save(entry);
    }

    @Transactional
    public void createEntryFromDto(JournalEntryDto dto) {
        JournalEntry entry = new JournalEntry();
        entry.setAmount(dto.getAmount());
        entry.setDescription(dto.getDescription());
        entry.setEntryDate(LocalDateTime.now());

        if (dto.getDebitAccountId() != null) {
            accountRepository.findById(dto.getDebitAccountId()).ifPresent(entry::setDebitAccount);
        }
        if (dto.getCreditAccountId() != null) {
            accountRepository.findById(dto.getCreditAccountId()).ifPresent(entry::setCreditAccount);
        }

        createEntry(entry);
    }

    public List<JournalEntry> findAllOrderByDate() {
        return journalEntryRepository.findAllByOrderByEntryDateDesc();
    }

    public List<JournalEntry> findAllByDateRange(LocalDate start, LocalDate end) {
        LocalDateTime startDateTime = (start != null) ? start.atStartOfDay() : null;
        LocalDateTime endDateTime = (end != null) ? end.atTime(LocalTime.MAX) : null;
        
        return journalEntryRepository.searchEntries(null, startDateTime, endDateTime);
    }
}