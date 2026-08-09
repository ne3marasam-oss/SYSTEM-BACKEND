package com.sch.sasing.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;

@Service
// 1. قمنا بإزالة @RequiredArgsConstructor لأننا سنعرف المنشئ أو نستخدم Autowired
public class ClearDataService {

    @PersistenceContext
    // 2. قمنا بإزالة كلمة final هنا لإصلاح الخط الأحمر
    private EntityManager entityManager;

    @Transactional
    public void clearDatabase() {
        // سيتم تعطيل فحص القيود (Foreign Key Checks) مؤقتاً لضمان المسح بدون أخطاء
        entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 0").executeUpdate();

        entityManager.createQuery("DELETE FROM Payment").executeUpdate();
        entityManager.createQuery("DELETE FROM StudentFee").executeUpdate();
        entityManager.createQuery("DELETE FROM JournalEntry").executeUpdate();
        entityManager.createQuery("DELETE FROM Expense").executeUpdate();
        entityManager.createQuery("DELETE FROM Transaction").executeUpdate();

        entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 1").executeUpdate();
    }
}