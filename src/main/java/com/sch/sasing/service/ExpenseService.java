package com.sch.sasing.service;

import com.sch.sasing.entity.*;
import com.sch.sasing.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final AccountRepository accountRepository;
    private final AcademicYearRepository academicYearRepository;
    private final JournalEntryRepository journalEntryRepository;

    public ExpenseService(ExpenseRepository expenseRepository, 
                          AccountRepository accountRepository, 
                          AcademicYearRepository academicYearRepository,
                          JournalEntryRepository journalEntryRepository) {
        this.expenseRepository = expenseRepository;
        this.accountRepository = accountRepository;
        this.academicYearRepository = academicYearRepository;
        this.journalEntryRepository = journalEntryRepository;
    }

    public BigDecimal getTotalNet() { return expenseRepository.sumActiveExpenses(); }
    public BigDecimal getTotalCancelled() { return expenseRepository.sumCancelledExpenses(); }
    public List<Expense> getAllExpenses() { return expenseRepository.findAllByOrderByExpenseDateDesc(); }

    public List<Expense> searchExpenses(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = (startDate != null) ? startDate.atStartOfDay() : null;
        LocalDateTime end = (endDate != null) ? endDate.atTime(23, 59, 59) : null;
        return expenseRepository.searchExpenses(start, end);
    }

    @Transactional
    public Expense saveExpense(Expense expense, Long paidFromAccountId) {
        AcademicYear activeYear = academicYearRepository.findByIsActiveTrue()
                .orElseThrow(() -> new RuntimeException("لا توجد سنة مالية نشطة"));
        
        expense.setAcademicYear(activeYear);
        if (expense.getExpenseDate() == null) {
            expense.setExpenseDate(LocalDateTime.now());
        }
        expense.setStatus("PAID");
        
        // حفظ المصروف أولاً للحصول على المعرف (ID)
        Expense savedExpense = expenseRepository.save(expense);

        // جلب حساب الدفع (مثل الصندوق أو البنك)
        Account creditAccount = accountRepository.findById(paidFromAccountId)
                .orElseThrow(() -> new RuntimeException("حساب الدفع غير موجود"));

        // جلب حساب المصروف نفسه (Debit Account) المرتبط بالمصروف
        Account debitAccount = savedExpense.getAccount();
        if (debitAccount == null) {
            throw new RuntimeException("بند المصروف (الحساب) غير محدد");
        }

        // ✅ إنشاء وتسجيل قيد محاسبي مزدوج تلقائياً
        JournalEntry entry = new JournalEntry();
        entry.setAcademicYear(activeYear);
        entry.setEntryDate(savedExpense.getExpenseDate());
        entry.setDebitAccount(debitAccount);    // المدين: حساب المصروف
        entry.setCreditAccount(creditAccount);  // الدائن: الصندوق أو البنك
        entry.setAmount(savedExpense.getAmount());
        entry.setTransactionType("EXPENSE");
        
        // تعيين رقم المرجع بوضوح هنا ليتم العثور عليه لاحقاً عند الإلغاء
        String refNum = "EXP-" + savedExpense.getId();
        entry.setReferenceNumber(refNum);
        
        entry.setDescription("سند صرف مصروف رقم: " + refNum + " - " + (savedExpense.getDescription() != null ? savedExpense.getDescription() : ""));
        entry.setIsActive(true);

        journalEntryRepository.save(entry);

        return savedExpense;
    }

    @Transactional
    public Expense cancelExpense(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("المصروف غير موجود برقم: " + id));
        
        if ("CANCELLED".equals(expense.getStatus())) {
            throw new RuntimeException("هذا المصروف ملغى مسبقاً");
        }

        expense.setStatus("CANCELLED");
        Expense savedExpense = expenseRepository.save(expense);

        // البحث عن القيد الأصلي إما برقم المرجع أو من خلال الوصف الذي يحتوي على رقم المصروف
        String refNumber = "EXP-" + expense.getId();
        
        JournalEntry originalEntry = journalEntryRepository.findByReferenceNumber(refNumber)
                .orElseGet(() -> {
                    // طريقة احتياطية للبحث في حال كان القيد القديم لم يفظ به رقم المرجع
                    List<JournalEntry> entries = journalEntryRepository.findByTransactionTypeAndDescriptionContaining("EXPENSE", refNumber);
                    return entries.isEmpty() ? null : entries.get(0);
                });

        if (originalEntry != null) {
            // إنشاء قيد عكسي تماماً (Reverse Entry)
            JournalEntry reversalEntry = new JournalEntry();
            reversalEntry.setAcademicYear(originalEntry.getAcademicYear());
            reversalEntry.setEntryDate(LocalDateTime.now());
            
            // عكس الحسابات: المدين يصبح دائن والعكس صحيح
            reversalEntry.setDebitAccount(originalEntry.getCreditAccount());   // المدين الجديد: الصندوق (ليعود إليه المبلغ)
            reversalEntry.setCreditAccount(originalEntry.getDebitAccount()); // الدائن الجديد: بند المصروف
            
            reversalEntry.setAmount(originalEntry.getAmount());
            reversalEntry.setTransactionType("EXPENSE_CANCELLATION");
            reversalEntry.setReferenceNumber("REV-" + refNumber);
            reversalEntry.setDescription("قيد عكسي لإلغاء سند صرف رقم: " + refNumber);
            reversalEntry.setIsActive(true);

            journalEntryRepository.save(reversalEntry);
        }

        return savedExpense;
    }

    @Transactional
    public Expense reimburseExpense(Long id, Long paidFromAccountId) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("المصروف غير موجود برقم: " + id));
        
        expense.setStatus("PAID");
        Expense savedExpense = expenseRepository.save(expense);

        AcademicYear activeYear = expense.getAcademicYear();
        if (activeYear == null) {
            activeYear = academicYearRepository.findByIsActiveTrue()
                    .orElseThrow(() -> new RuntimeException("لا توجد سنة مالية نشطة"));
        }

        // جلب حساب الدفع المحدد (مثل صندوق المحاسب أو البنك) بناءً على المعرف المرسل
        Account creditAccount = accountRepository.findById(paidFromAccountId)
                .orElseThrow(() -> new RuntimeException("حساب الدفع غير موجود"));

        Account debitAccount = savedExpense.getAccount();
        if (debitAccount == null) {
            throw new RuntimeException("بند المصروف (الحساب) غير محدد");
        }

        JournalEntry entry = new JournalEntry();
        entry.setAcademicYear(activeYear);
        entry.setEntryDate(LocalDateTime.now());
        entry.setDebitAccount(debitAccount);    // المدين: بند المصروف (صيانة ونظافة مثلاً)
        entry.setCreditAccount(creditAccount);  // الدائن: صندوق المحاسب / البنك
        entry.setAmount(savedExpense.getAmount());
        entry.setTransactionType("EXPENSE");
        
        String refNum = "EXP-" + savedExpense.getId();
        entry.setReferenceNumber(refNum);
        entry.setDescription("سند صرف (إعادة صرف) للمصروف رقم: " + savedExpense.getId());
        entry.setIsActive(true);

        journalEntryRepository.save(entry);

        return savedExpense;
    }}