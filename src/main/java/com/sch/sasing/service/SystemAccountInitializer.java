package com.sch.sasing.service;

import com.sch.sasing.entity.Account;
import com.sch.sasing.repository.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class SystemAccountInitializer implements CommandLineRunner {
    private final AccountRepository accountRepository;

    public SystemAccountInitializer(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public void run(String... args) {
        // تم تعطيل الاستدعاء مؤقتاً لتجنب خطأ null value في قاعدة البيانات
        // initializeEssentialAccounts();
    }

    private void initializeEssentialAccounts() {
        /* تم تعليق محتوى الدالة بالكامل لضمان عدم حدوث خطأ أثناء التشغيل
        if (accountRepository.findByName("الأرباح المحتجزة").isEmpty()) {
            Account retainedEarnings = new Account();
            retainedEarnings.setName("الأرباح المحتجزة");
            retainedEarnings.setAccountCode("3201");
            retainedEarnings.setAccountType("EQUITY");
            retainedEarnings.setCurrentBalance(BigDecimal.ZERO);
            accountRepository.save(retainedEarnings);
            System.out.println("تم إنشاء حساب 'الأرباح المحتجزة' بنجاح.");
        }
        
        if (accountRepository.findByName("ملخص الدخل").isEmpty()) {
            Account incomeSummary = new Account();
            incomeSummary.setName("ملخص الدخل");
            incomeSummary.setAccountCode("9000");
            incomeSummary.setAccountType("SUMMARY");
            incomeSummary.setCurrentBalance(BigDecimal.ZERO);
            accountRepository.save(incomeSummary);
            System.out.println("تم إنشاء حساب 'ملخص الدخل' بنجاح.");
        }
        */
    }
}