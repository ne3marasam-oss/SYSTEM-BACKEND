package com.sch.sasing.service;

import com.sch.sasing.entity.AcademicYear;
import com.sch.sasing.entity.Account;
import com.sch.sasing.entity.Employee;
import com.sch.sasing.entity.JournalEntry;
import com.sch.sasing.entity.PayrollRecord;
import com.sch.sasing.repository.AcademicYearRepository;
import com.sch.sasing.repository.AccountRepository;
import com.sch.sasing.repository.EmployeeRepository;
import com.sch.sasing.repository.JournalEntryRepository;
import com.sch.sasing.repository.PayrollRecordRepository;
import com.sch.sasing.repository.SalaryAdvanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PayrollService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PayrollRecordRepository payrollRecordRepository;

    @Autowired
    private SalaryAdvanceRepository salaryAdvanceRepository;

    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AcademicYearRepository academicYearRepository;

    /**
     * جلب كافة السجلات لعرض البيانات في الجدول
     */
    public List<PayrollRecord> getAllRecords() {
        return payrollRecordRepository.findAll();
    }

    /**
     * إلغاء سجل راتب وأرشفته محاسبياً مع عكس القيد المحاسبي المرتبط به
     */
    @Transactional
    public void cancelPayroll(Long id) {
        PayrollRecord record = payrollRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("سجل الراتب غير موجود."));
        
        // تغيير الحالة إلى ملغى ليبقى في الأرشيف المالي
        record.setPaymentStatus("Canceled");
        payrollRecordRepository.save(record);

        // البحث عن القيد المحاسبي المرتبط بهذا الراتب وعكسه تلقائياً
        String referenceNumber = "PAY-" + record.getId();
        Optional<JournalEntry> existingEntryOpt = journalEntryRepository.findByReferenceNumber(referenceNumber);
        
        if (existingEntryOpt.isPresent()) {
            JournalEntry originalEntry = existingEntryOpt.get();
            
            // جلب السنة الأكاديمية النشطة
            AcademicYear activeAcademicYear = academicYearRepository.findByIsActiveTrue()
                    .orElse(null);

            // إنشاء قيد عكسي لتسوية الحسابات (جعل المدين داحناً والدائن مديناً)
            JournalEntry reversalEntry = new JournalEntry();
            reversalEntry.setEntryDate(LocalDate.now().atStartOfDay());
            reversalEntry.setDebitAccount(originalEntry.getCreditAccount());   // عكس الحساب
            reversalEntry.setCreditAccount(originalEntry.getDebitAccount()); // عكس الحساب
            reversalEntry.setAmount(originalEntry.getAmount());
            reversalEntry.setTransactionType("PAYROLL_CANCELLATION");
            
            String employeeName = (record.getEmployee() != null && record.getEmployee().getFullName() != null) 
                    ? record.getEmployee().getFullName() 
                    : "موظف";
            
            reversalEntry.setDescription("إلغاء وعكس راتب شهر " + record.getPayrollMonth() + "/" + record.getPayrollYear() + " للموظف: " + employeeName);
            reversalEntry.setReferenceNumber("REV-PAY-" + record.getId());
            reversalEntry.setIsActive(true);

            if (activeAcademicYear != null) {
                reversalEntry.setAcademicYear(activeAcademicYear);
            }

            journalEntryRepository.save(reversalEntry);
        }

        // أيضاً إذا كان هناك قيد تسوية سلفة مرتبط بهذا الراتب، يمكن عكسه أو التعامل معه بحسب الحاجة
        String advanceSettlementRef = "PAY-" + record.getId();
        Optional<JournalEntry> settlementEntryOpt = journalEntryRepository.findByReferenceNumber(advanceSettlementRef);
        if (settlementEntryOpt.isPresent()) {
            JournalEntry origSettlement = settlementEntryOpt.get();
            JournalEntry revSettlement = new JournalEntry();
            revSettlement.setEntryDate(LocalDate.now().atStartOfDay());
            revSettlement.setDebitAccount(origSettlement.getCreditAccount());
            revSettlement.setCreditAccount(origSettlement.getDebitAccount());
            revSettlement.setAmount(origSettlement.getAmount());
            revSettlement.setTransactionType("ADVANCE_SETTLEMENT_CANCELLATION");
            revSettlement.setDescription("إلغاء تسوية سلفة مرتبطة براتب شهر " + record.getPayrollMonth() + "/" + record.getPayrollYear());
            revSettlement.setReferenceNumber("REV-SETTLEMENT-" + record.getId());
            revSettlement.setIsActive(true);
            if (origSettlement.getAcademicYear() != null) {
                revSettlement.setAcademicYear(origSettlement.getAcademicYear());
            }
            journalEntryRepository.save(revSettlement);
        }
    }

    /**
     * حفظ سجل راتب (إدخال يدوي) مع تمرير حساب مصروف ومعرف حساب الصندوق/البنك للدفع
     */
    @Transactional
    public PayrollRecord savePayroll(PayrollRecord record, Long paidFromAccountId, Long salaryExpenseAccountId) {
        if (record.getEmployee() == null || record.getEmployee().getId() == null) {
            throw new RuntimeException("يجب اختيار موظف بشكل صحيح.");
        }

        Long employeeId = record.getEmployee().getId();
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("الموظف غير موجود."));

        record.setEmployee(employee);

        // التحقق من عدم التكرار لنفس الشهر والسنة (مع استبعاد الملغي)
        Optional<PayrollRecord> duplicate = payrollRecordRepository
                .findActiveByEmployeeAndMonthAndYear(
                        employeeId,
                        record.getPayrollMonth(),
                        record.getPayrollYear());

        if (duplicate.isPresent()) {
            throw new RuntimeException("هذا الراتب مسجل مسبقاً لهذا الموظف في نفس الفترة ولا يمكن تكراره إلا إذا تم إلغاء السجل السابق.");
        }

        // حساب القيم تلقائياً إذا لم يتم إرسالها من الواجهة الأمامية
        if (record.getBasicSalary() == null)
            record.setBasicSalary(employee.getBasicSalary());

        BigDecimal gross = record.getGrossSalary() != null ? record.getGrossSalary() : record.getBasicSalary();
        BigDecimal deductions = record.getDeductions() != null ? record.getDeductions() : BigDecimal.ZERO;

        if (record.getNetSalary() == null) {
            record.setNetSalary(gross.subtract(deductions));
        }

        if (record.getPaymentDate() == null)
            record.setPaymentDate(LocalDate.now());
            
        // التأكد من أن حالة الدفع ليست ملغية عند الحفظ الجديد
        if (record.getPaymentStatus() == null) {
            record.setPaymentStatus("Paid");
        }

        PayrollRecord savedRecord = payrollRecordRepository.save(record);

        // إنشاء وتسجيل القيد المحاسبي المزدوج تلقائياً للراتب وتسوية السلف
        createPayrollJournalEntry(savedRecord, paidFromAccountId, salaryExpenseAccountId);

        return savedRecord;
    }

    public List<PayrollRecord> getPayrollByMonthAndYear(Integer month, Integer year) {
        return payrollRecordRepository.findByPayrollMonthAndPayrollYear(month, year);
    }

    public List<PayrollRecord> getPayrollsByEmployeeId(Long employeeId) {
        return payrollRecordRepository.findByEmployee_Id(employeeId);
    }

    @Transactional
    public List<PayrollRecord> generateMonthlyPayroll(Integer month, Integer year, Long paidFromAccountId, Long salaryExpenseAccountId) {
        List<Employee> activeEmployees = employeeRepository.findAll();
        for (Employee emp : activeEmployees) {
            try {
                // استخدام التحقق النشط لتجاوز الملغي
                boolean activeExists = payrollRecordRepository
                        .findActiveByEmployeeAndMonthAndYear(emp.getId(), month, year)
                        .isPresent();

                if (!activeExists) {
                    generatePayroll(emp.getId(), month, year, paidFromAccountId, salaryExpenseAccountId);
                }
           } catch (Exception e) {
                System.err.println("خطأ أثناء توليد راتب الموظف: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return getPayrollByMonthAndYear(month, year);
    }

    @Transactional
    public PayrollRecord generatePayroll(Long employeeId, Integer month, Integer year, Long paidFromAccountId, Long salaryExpenseAccountId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("الموظف غير موجود"));

        if (!"Active".equalsIgnoreCase(employee.getStatus())) {
            throw new RuntimeException("الموظف غير نشط.");
        }

        // التحقق الإضافي للتأكد من عدم وجود سجل نشط لنفس الشهر
        boolean activeExists = payrollRecordRepository
                .findActiveByEmployeeAndMonthAndYear(employeeId, month, year)
                .isPresent();
                
        if (activeExists) {
            throw new RuntimeException("يوجد راتب نشط مسبقاً لهذا الموظف في هذا الشهر.");
        }

        BigDecimal basicSalary = employee.getBasicSalary();
        BigDecimal totalAdvances = salaryAdvanceRepository
                .sumAmountByEmployeeIdAndDeductionMonth(employeeId, month, year);

        if (totalAdvances == null)
            totalAdvances = BigDecimal.ZERO;

        BigDecimal netSalary = (basicSalary != null ? basicSalary : BigDecimal.ZERO).subtract(totalAdvances);

        PayrollRecord record = new PayrollRecord();
        record.setEmployee(employee);
        record.setBasicSalary(basicSalary);
        record.setGrossSalary(basicSalary); 
        record.setDeductions(totalAdvances); 
        record.setNetSalary(netSalary);
        record.setPayrollMonth(month);
        record.setPayrollYear(year);
        record.setPaymentDate(LocalDate.now());
        record.setPaymentStatus("Paid");
        record.setPaymentMethod("Bank Transfer");

        PayrollRecord savedRecord = payrollRecordRepository.save(record);

        // إنشاء القيد المحاسبي للتوليد الشهري أيضاً مع معالجة السلف
        createPayrollJournalEntry(savedRecord, paidFromAccountId, salaryExpenseAccountId);

        return savedRecord;
    }

    /**
     * دالة مساعدة لإنشاء القيد المحاسبي الخاص بالرواتب وتسوية السلف تلقائياً
     */
    private void createPayrollJournalEntry(PayrollRecord record, Long paidFromAccountId, Long salaryExpenseAccountId) {
        if (paidFromAccountId == null || salaryExpenseAccountId == null) {
            throw new RuntimeException("يجب تحديد حساب مصروف الرواتب وحساب الدفع (الصندوق/البنك) لإنشاء القيد المحاسبي.");
        }

        Account expenseAccount = accountRepository.findById(salaryExpenseAccountId)
                .orElseThrow(() -> new RuntimeException("حساب مصروف الرواتب غير موجود في دليل الحسابات"));
        
        Account creditAccount = accountRepository.findById(paidFromAccountId)
                .orElseThrow(() -> new RuntimeException("حساب الدفع (الصندوق/البنك) غير موجود في دليل الحسابات"));

        // جلب السنة الأكاديمية النشطة حالياً
        AcademicYear activeAcademicYear = academicYearRepository.findByIsActiveTrue()
                .orElse(null);

        String employeeName = (record.getEmployee() != null && record.getEmployee().getFullName() != null) 
                ? record.getEmployee().getFullName() 
                : "موظف";

        // 1. قيد صرف صافي الراتب من الصندوق/البنك
        JournalEntry entry = new JournalEntry();
        entry.setEntryDate(record.getPaymentDate().atStartOfDay());
        entry.setDebitAccount(expenseAccount);   // مدين: مصروف الرواتب
        entry.setCreditAccount(creditAccount); // دائن: الصندوق أو البنك
        entry.setAmount(record.getNetSalary());
        entry.setTransactionType("PAYROLL");
        entry.setDescription("صرف راتب شهر " + record.getPayrollMonth() + "/" + record.getPayrollYear() + " للموظف: " + employeeName);
        entry.setReferenceNumber("PAY-" + record.getId());
        entry.setIsActive(true);

        if (activeAcademicYear != null) {
            entry.setAcademicYear(activeAcademicYear);
        }
        journalEntryRepository.save(entry);

        // 2. إذا كانت هناك خصومات سلف، يتم إنشاء قيد تسوية لإقفال حساب ذمم الموظفين (الكود 1104) بدون أي زيادة في رقم السند
        BigDecimal deductions = record.getDeductions() != null ? record.getDeductions() : BigDecimal.ZERO;
        if (deductions.compareTo(BigDecimal.ZERO) > 0) {
            Account advancesAccount = accountRepository.findByAccountCode("1104")
                    .orElseThrow(() -> new RuntimeException("حساب ذمم الموظفين (السلف) برمز 1104 غير موجود في دليل الحسابات"));

            JournalEntry settlementEntry = new JournalEntry();
            settlementEntry.setEntryDate(record.getPaymentDate().atStartOfDay());
            settlementEntry.setDebitAccount(expenseAccount);     // مدين: جزء الراتب المغطى بالسلفة
            settlementEntry.setCreditAccount(advancesAccount);   // دائن: تخفيض وتصفير ذمم الموظفين
            settlementEntry.setAmount(deductions);
            settlementEntry.setTransactionType("ADVANCE_SETTLEMENT");
            settlementEntry.setDescription("تسوية وإقفال سلفة شهر " + record.getPayrollMonth() + "/" + record.getPayrollYear() + " للموظف: " + employeeName);
            settlementEntry.setReferenceNumber("PAY-" + record.getId());
            settlementEntry.setIsActive(true);

            if (activeAcademicYear != null) {
                settlementEntry.setAcademicYear(activeAcademicYear);
            }
            journalEntryRepository.save(settlementEntry);
        }
    }
}