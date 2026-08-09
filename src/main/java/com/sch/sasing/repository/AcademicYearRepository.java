package com.sch.sasing.repository;

import com.sch.sasing.entity.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AcademicYearRepository extends JpaRepository<AcademicYear, Long> {

    // البحث عن السنة بواسطة الاسم (تأكد من مطابقة اسم الحقل في الـ Entity)
    Optional<AcademicYear> findByName(String name);

    // التحقق من وجود سنة بنفس الاسم
    boolean existsByName(String name);

    // --- التعديل الأهم لحل مشكلة التحويل ---
    // البحث عن السنة الدراسية المفعلة (تطابق findByIsActiveTrue)
    Optional<AcademicYear> findByIsActiveTrue();

    // البحث عن الحالة العامة (مفيد في حالات أخرى)
    Optional<AcademicYear> findByIsActive(boolean isActive);

    // استعلام مخصص لإلغاء تفعيل جميع السنوات (مفيد عند تفعيل سنة جديدة)
    @Modifying
    @Query("UPDATE AcademicYear ay SET ay.isActive = false")
    void deactivateAllYears();
}