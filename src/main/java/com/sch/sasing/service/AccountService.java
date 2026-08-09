package com.sch.sasing.service;

import com.sch.sasing.entity.Account;
import com.sch.sasing.entity.JournalEntry;
import com.sch.sasing.repository.AccountRepository;
import com.sch.sasing.repository.JournalEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 1. جلب كل الحسابات (مسطحة) مع جلسة آمنة
    @Transactional(readOnly = true)
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // 2. جلب شجرة الحسابات (الحسابات الجذرية الرئيسية فقط مع أطفالها)
    @Transactional(readOnly = true)
    public List<Account> getTreeAccounts() {
        List<Account> roots = accountRepository.findByParentIsNull();
        // تهيئة قائمة الأطفال داخل المعاملة لضمان التحميل الآمن
        roots.forEach(this::initializeChildren);
        return roots;
    }

    private void initializeChildren(Account account) {
        if (account.getChildren() != null) {
            account.getChildren().size(); // إجبار Hibernate على جلب القائمة
            account.getChildren().forEach(this::initializeChildren);
        }
    }

    // 🌟 دالة جديدة لجلب حسابات الصناديق والبنوك فقط لعمليات الدفع والصرف
    @Transactional(readOnly = true)
    public List<Account> getCashAndBankAccounts() {
        List<Account> allAccounts = accountRepository.findAll();
        return allAccounts.stream()
                .filter(acc -> {
                    String name = acc.getName() != null ? acc.getName() : "";
                    String code = acc.getAccountCode() != null ? acc.getAccountCode() : (acc.getCode() != null ? acc.getCode() : "");
                    String type = acc.getAccountType() != null ? acc.getAccountType() : (acc.getType() != null ? acc.getType() : "");
                    
                    // التصفية بناءً على الكود أو الاسم أو النوع لتشمل الصناديق والبنوك حصراً
                    boolean isCashOrBank = code.startsWith("1101") || code.startsWith("1102") || 
                                           name.contains("صندوق") || name.contains("بنك") || name.contains("النقدية") ||
                                           type.equalsIgnoreCase("cash") || type.equalsIgnoreCase("bank");
                    
                    // استبعاد الحسابات الرئيسية التي تحتوي على أبناء (إذا كانت شجرة) لضمان اختيار الحساب الفرعي مباشرة
                    boolean isLeaf = acc.getChildren() == null || acc.getChildren().isEmpty();
                    
                    return isCashOrBank && isLeaf;
                })
                .collect(Collectors.toList());
    }

    // 3. جلب حساب محدد عبر ID
    @Transactional(readOnly = true)
    public Optional<Account> getAccountById(Long id) {
        return accountRepository.findById(id);
    }

    // 4. إنشاء وحفظ حساب جديد مع توليد الكود تسلسلياً تلقائياً تحت الحساب الأب
    @Transactional
    public Account createAccount(Account account, String parentCode) {
        // 1. تحديد الحساب الأب بناءً على الكود المرسل أو الكائن المرتبط
        if ((parentCode == null || parentCode.trim().isEmpty()) && account.getParent() != null) {
            parentCode = account.getParent().getAccountCode();
        }

        if (parentCode != null && !parentCode.trim().isEmpty()) {
            final String searchCode = parentCode.trim();
            Account parentAccount = accountRepository.findByAccountCode(searchCode)
                    .orElseGet(() -> accountRepository.findByCode(searchCode).orElse(null));

            if (parentAccount != null) {
                account.setParent(parentAccount);
                if (account.getAccountType() == null || account.getAccountType().isEmpty()) {
                    account.setAccountType(parentAccount.getAccountType());
                    account.setType(parentAccount.getType());
                }

                // 2. التوليد التلقائي للكود التسلسلي إذا لم يُدخل المستخدم كوداً
                if (account.getAccountCode() == null || account.getAccountCode().trim().isEmpty()) {
                    String generatedCode = generateNextSubCode(parentAccount);
                    account.setAccountCode(generatedCode);
                    account.setCode(generatedCode);
                }
            }
        }

        if (account.getCreatedAt() == null) {
            account.setCreatedAt(LocalDateTime.now());
        }

        if (account.getCurrentBalance() == null) {
            account.setCurrentBalance(BigDecimal.ZERO);
        }

        return accountRepository.save(account);
    }

    // دالة مساعدة لتوليد الكود التسلسلي التالي تحت الحساب الأب
    private String generateNextSubCode(Account parent) {
        if (parent.getChildren() != null && !parent.getChildren().isEmpty()) {
            int maxSuffix = parent.getChildren().stream()
                .map(Account::getAccountCode)
                .filter(code -> code != null && code.startsWith(parent.getAccountCode()))
                .mapToInt(code -> {
                    try {
                        String suffix = code.substring(parent.getAccountCode().length());
                        return Integer.parseInt(suffix);
                    } catch (Exception e) {
                        return 0;
                    }
                })
                .max().orElse(0);
            
            return parent.getAccountCode() + (maxSuffix + 1);
        }
        
        return parent.getAccountCode() + "2"; 
    }

    // 🌟 إنشاء الحسابات الفرعية للإيرادات والرسوم تلقائياً عند بدء النظام أو الطلب
    @Transactional
    public void initializeFeeSubAccounts() {
        Account parentRevenue = accountRepository.findByAnyCode("4").orElse(null);
        if (parentRevenue == null) {
            parentRevenue = accountRepository.findByAnyCode("4000").orElse(null);
        }
        
        if (parentRevenue == null) {
            parentRevenue = accountRepository.findByName("الإيرادات").orElse(null);
        }

        if (parentRevenue == null) return;

        createSubAccountIfNotExists("4101", "إيرادات الرسوم الدراسية", parentRevenue, "revenue");
        createSubAccountIfNotExists("4102", "إيرادات رسوم التسجيل", parentRevenue, "revenue");
        createSubAccountIfNotExists("4103", "إيرادات رسوم الكتب", parentRevenue, "revenue");
        createSubAccountIfNotExists("4104", "إيرادات رسوم الباص", parentRevenue, "revenue");
        createSubAccountIfNotExists("4105", "إيرادات رسوم الزي المدرسي", parentRevenue, "revenue");
    }

    private void createSubAccountIfNotExists(String code, String name, Account parent, String type) {
        Optional<Account> existing = accountRepository.findByAnyCode(code);
        if (existing.isEmpty()) {
            Account acc = new Account();
            acc.setAccountCode(code);
            acc.setCode(code);
            acc.setName(name);
            acc.setAccountName(name);
            acc.setParent(parent);
            acc.setAccountType(type);
            acc.setType(type);
            acc.setCategory("sub");
            acc.setCurrentBalance(BigDecimal.ZERO);
            acc.setCreatedAt(LocalDateTime.now());
            accountRepository.save(acc);
        }
    }

    // 5. تعديل بيانات الحساب
    @Transactional
    public Account updateAccount(Long id, Account newDetails) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("الحساب غير موجود بـ ID: " + id));

        if (newDetails.getName() != null && !newDetails.getName().isEmpty()) {
            account.setName(newDetails.getName());
        } else if (newDetails.getAccountName() != null && !newDetails.getAccountName().isEmpty()) {
            account.setName(newDetails.getAccountName());
        }

        if (newDetails.getCategory() != null && !newDetails.getCategory().isEmpty()) {
            account.setCategory(newDetails.getCategory());
        }

        if (newDetails.getAccountType() != null && !newDetails.getAccountType().isEmpty()) {
            account.setAccountType(newDetails.getAccountType());
            account.setType(newDetails.getAccountType());
        }

        return accountRepository.save(account);
    }

    // 6. حذف الحساب مع الضوابط المحاسبية
    @Transactional
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("الحساب غير موجود بـ ID: " + id));

        if (account.getChildren() != null && !account.getChildren().isEmpty()) {
            throw new IllegalStateException("لا يمكن حذف هذا الحساب لأنه يحتوي على حسابات فرعية تابعة له.");
        }

        String checkJournalSql = "SELECT COUNT(*) FROM journal_entries WHERE debit_account_id = ? OR credit_account_id = ?";
        Integer count = 0;
        try {
            count = jdbcTemplate.queryForObject(checkJournalSql, Integer.class, id, id);
        } catch (Exception ignored) {
            try {
                String checkDetailsSql = "SELECT COUNT(*) FROM journal_entry_details WHERE account_id = ?";
                count = jdbcTemplate.queryForObject(checkDetailsSql, Integer.class, id);
            } catch (Exception e) {
                count = 0;
            }
        }

        if (count != null && count > 0) {
            throw new IllegalStateException("لا يمكن حذف الحساب لوجود حركات مالية مسجلة عليه، يمكنك تعطيله بدلاً من ذلك.");
        }

        accountRepository.delete(account);
    }

    // 7. احتساب الرصيد الحالي من واقع القيود
    @Transactional(readOnly = true)
    public BigDecimal calculateCurrentBalance(Long accountId) {
        List<JournalEntry> entries = journalEntryRepository.findByAccountId(accountId);

        BigDecimal balance = BigDecimal.ZERO;

        if (entries == null || entries.isEmpty()) {
            return balance;
        }

        for (JournalEntry entry : entries) {
            if (entry.getAmount() == null) continue;

            if (entry.getDebitAccount() != null && entry.getDebitAccount().getId().equals(accountId)) {
                balance = balance.add(entry.getAmount());
            } else if (entry.getCreditAccount() != null && entry.getCreditAccount().getId().equals(accountId)) {
                balance = balance.subtract(entry.getAmount());
            }
        }
        return balance;
    }
}