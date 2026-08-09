package com.sch.sasing.repository;

import com.sch.sasing.entity.JournalEntry;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional; // ✅ لا تنسَ إضافة هذا الـ Import

@Repository
public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {

    /**
     * ✅ البحث العام في القيود مع الفلترة بالتواريخ والسنة
     */
    @EntityGraph(attributePaths = {"academicYear", "debitAccount", "creditAccount"})
    @Query("SELECT j FROM JournalEntry j WHERE " +
           "(:yearId IS NULL OR j.academicYear.id = :yearId) AND " +
           "(cast(:startDate as timestamp) IS NULL OR j.entryDate >= :startDate) AND " +
           "(cast(:endDate as timestamp) IS NULL OR j.entryDate <= :endDate) " +
           "ORDER BY j.entryDate DESC")
    List<JournalEntry> searchEntries(
            @Param("yearId") Long yearId, 
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate);

    /**
     * ✅ دالة دفتر الأستاذ الأساسية - تجلب الحركات (مدين أو دائن) مرتبة زمنياً
     */
    @EntityGraph(attributePaths = {"academicYear", "debitAccount", "creditAccount"})
    @Query("SELECT j FROM JournalEntry j WHERE j.debitAccount.id = :accId OR j.creditAccount.id = :accId ORDER BY j.entryDate ASC")
    List<JournalEntry> findByAccountId(@Param("accId") Long accId);

    /**
     * ✅ جلب الكل للعرض الافتراضي مع تحميل الحسابات مسبقاً
     */
    @EntityGraph(attributePaths = {"academicYear", "debitAccount", "creditAccount"})
    List<JournalEntry> findAllByOrderByEntryDateDesc();
    List<JournalEntry> findByTransactionTypeAndDescriptionContaining(String transactionType, String description);

    /**
     * ✅ البحث عن القيد المحاسبي برقم المرجع (مطلوبة لعكس القيد عند إلغاء الرواتب)
     */
    @EntityGraph(attributePaths = {"academicYear", "debitAccount", "creditAccount"})
    Optional<JournalEntry> findByReferenceNumber(String referenceNumber);
}