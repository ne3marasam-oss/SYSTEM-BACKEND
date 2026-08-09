package com.sch.sasing.repository;

import com.sch.sasing.entity.StudentFeeInstallment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentInstallmentRepository extends JpaRepository<StudentFeeInstallment, Long> {
    
    // جلب كافة الأقساط الخاصة برسوم طالب معين
    List<StudentFeeInstallment> findByStudentFeeId(Long studentFeeId);
}