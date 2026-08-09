package com.sch.sasing.service;

import com.sch.sasing.entity.SalaryAdvance;
import com.sch.sasing.entity.JournalEntry;
import com.sch.sasing.entity.Account;
import com.sch.sasing.entity.AcademicYear;
import com.sch.sasing.repository.SalaryAdvanceRepository;
import com.sch.sasing.repository.EmployeeRepository;
import com.sch.sasing.repository.JournalEntryRepository;
import com.sch.sasing.repository.AccountRepository;
import com.sch.sasing.repository.AcademicYearRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SalaryAdvanceService {
    private final SalaryAdvanceRepository salaryAdvanceRepository;
    private final EmployeeRepository employeeRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final AccountRepository accountRepository;
    private final AcademicYearRepository academicYearRepository;

    public SalaryAdvanceService(SalaryAdvanceRepository salaryAdvanceRepository,
            EmployeeRepository employeeRepository,
            JournalEntryRepository journalEntryRepository,
            AccountRepository accountRepository,
            AcademicYearRepository academicYearRepository) {
        this.salaryAdvanceRepository = salaryAdvanceRepository;
        this.employeeRepository = employeeRepository;
        this.journalEntryRepository = journalEntryRepository;
        this.accountRepository = accountRepository;
        this.academicYearRepository = academicYearRepository;
    }

    public SalaryAdvance save(SalaryAdvance advance) {
        // تم إلغاء شرط الـ isSalaryAlreadyPaid هنا لتجنب منع الموظف من أخذ سلفة 
        // طالما أن راتبه لم يُصرف أو تم إلغاؤه.

        // 1. التحقق من وجود الموظف وراتبه الأساسي
        BigDecimal basicSalary = employeeRepository.findBasicSalaryById(advance.getEmployeeId());
        if (basicSalary == null)
            throw new IllegalArgumentException("الموظف غير موجود.");

        // 2. التحقق من مجموع السلف لنفس شهر الخصم
        BigDecimal existing = salaryAdvanceRepository.sumAmountByEmployeeIdAndDeductionMonth(
                advance.getEmployeeId(), advance.getDeductionMonth(), advance.getDeductionYear());

        BigDecimal total = (existing == null ? BigDecimal.ZERO : existing).add(advance.getAmount());

        if (total.compareTo(basicSalary) > 0) {
            throw new IllegalArgumentException("المجموع يتجاوز الراتب الأساسي.");
        }

        // 3. ملء الحقول التلقائية
        LocalDateTime now = LocalDateTime.now();
        advance.setCreatedAt(now);
        advance.setRecordingTimestamp(now);

        // 4. حفظ السلفة أولاً للحصول على الـ ID
        SalaryAdvance savedAdvance = salaryAdvanceRepository.save(advance);

        // 5. إنشاء القيد المحاسبي بالاتجاة المحاسبي الصحيح للسلف
        JournalEntry entry = new JournalEntry();
        entry.setTransactionType("EXPENSE"); 
        entry.setDescription("صرف سلفة للموظف رقم: " + advance.getEmployeeId());
        entry.setAmount(advance.getAmount());
        entry.setEntryDate(savedAdvance.getAdvanceDate() != null ? savedAdvance.getAdvanceDate().atStartOfDay() : LocalDateTime.now());
        
        // تعديل رقم المرجع ليصبح برقم السلفة مباشرة وبدون أرقام عشوائية طويلة
        entry.setReferenceNumber("ADV-" + savedAdvance.getId());

        // حساب سلف الموظفين (مدين) - الكود الجديد 1104
        Account debitAcc = accountRepository.findByAccountCode("1104").orElse(null);
        
        // حساب الصندوق (دائن) - الكود الجديد لصندوق المحاسب 1102
        Account creditAcc = accountRepository.findByAccountCode("1102").orElse(null);
        
        // جلب السنة الأكاديمية الفعالة
        AcademicYear yearObj = academicYearRepository.findById(1L).orElse(null);

        entry.setDebitAccount(debitAcc);   
        entry.setCreditAccount(creditAcc); 
        entry.setAcademicYear(yearObj);

        journalEntryRepository.save(entry);

        return savedAdvance;
    }

    @Transactional
    public void cancelAdvance(Long advanceId) {
        SalaryAdvance advance = salaryAdvanceRepository.findById(advanceId)
                .orElseThrow(() -> new RuntimeException("السلفة غير موجودة برقم: " + advanceId));

        JournalEntry reversalEntry = new JournalEntry();
        reversalEntry.setTransactionType("ADVANCE_CANCELLATION");
        reversalEntry.setDescription("إلغاء وعكس سلفة للموظف رقم: " + advance.getEmployeeId());
        reversalEntry.setAmount(advance.getAmount());
        reversalEntry.setEntryDate(LocalDateTime.now());
        
        // تعديل رقم مرجع الإلغاء ليصبح مرتباً برقم السلفة
        reversalEntry.setReferenceNumber("REV-ADV-" + advance.getId());

        // عند الإلغاء يتم عكس الحسابات: الصندوق مدين، وسلف الموظفين دائن
        Account debitAcc = accountRepository.findByAccountCode("1102").orElse(null);
        Account creditAcc = accountRepository.findByAccountCode("1104").orElse(null);
        AcademicYear yearObj = academicYearRepository.findById(1L).orElse(null);

        reversalEntry.setDebitAccount(debitAcc);   
        reversalEntry.setCreditAccount(creditAcc); 
        reversalEntry.setAcademicYear(yearObj);

        journalEntryRepository.save(reversalEntry);

        salaryAdvanceRepository.delete(advance);
    }

    public List<SalaryAdvance> getAllSalaryAdvances() {
        return salaryAdvanceRepository.findAll();
    }

    public List<SalaryAdvance> findByEmployeeAndDeductionMonth(Long empId, Integer month, Integer year) {
        return salaryAdvanceRepository.findByEmployeeIdAndDeductionMonthAndDeductionYear(empId, month, year);
    }
}