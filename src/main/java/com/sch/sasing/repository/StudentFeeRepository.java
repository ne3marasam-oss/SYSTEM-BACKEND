package com.sch.sasing.repository;

import com.sch.sasing.entity.StudentFee;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentFeeRepository extends JpaRepository<StudentFee, Long> {

    // 1. البحث عن سجل رسوم محدد لطالب معين في سنة دراسية محددة (لمنع التكرار)
    Optional<StudentFee> findByStudent_IdAndAcademicYear_Id(Long studentId, Long academicYearId);

    // 2. جلب جميع الرسوم الخاصة بطالب معين
    List<StudentFee> findByStudent_Id(Long studentId);

    // 3. جلب الرسوم الخاصة بسنة أكاديمية معينة (مفيد للتقارير السنوية)
    List<StudentFee> findByAcademicYear_Id(Long academicYearId);

    // 4. استعلام اختياري: جلب الرسوم التي تحتوي على خدمة الباص (أكبر من 0)
    // List<StudentFee> findByTransportFeeGreaterThan(java.math.BigDecimal amount);

    @EntityGraph(attributePaths = {"student", "academicYear"})
    List<StudentFee> findAll();

  
}
