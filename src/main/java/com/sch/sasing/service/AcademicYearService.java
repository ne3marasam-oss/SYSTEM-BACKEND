package com.sch.sasing.service;

import com.sch.sasing.entity.AcademicYear;
import com.sch.sasing.repository.AcademicYearRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class AcademicYearService {

    @Autowired
    private AcademicYearRepository academicYearRepository;

    // --- الدالة الجديدة المضافة لجلب السنة النشطة حالياً ---
    public Optional<AcademicYear> findActiveYear() {
        // نبحث عن السنة التي يكون فيها حقل isActive يساوي true
        return academicYearRepository.findAll().stream()
                .filter(year -> Boolean.TRUE.equals(year.getIsActive()))
                .findFirst();
    }

    // جلب كل السنوات الدراسية
    public List<AcademicYear> findAll() {
        return academicYearRepository.findAll();
    }

    // البحث عن سنة محددة بواسطة الـ ID
    public Optional<AcademicYear> findById(Long id) {
        return academicYearRepository.findById(id);
    }

    // حفظ أو تحديث سنة دراسية
    @Transactional 
    public AcademicYear save(AcademicYear academicYear) {
        if (academicYear.getId() == null) {
            if (academicYear.getIsActive() == null) academicYear.setIsActive(true);
            if (academicYear.getStatus() == null) academicYear.setStatus("ACTIVE");
        }
        return academicYearRepository.save(academicYear);
    }

    // حذف سنة دراسية
    @Transactional
    public void deleteById(Long id) {
        if (academicYearRepository.existsById(id)) {
            academicYearRepository.deleteById(id);
        } else {
            throw new RuntimeException("Academic Year not found with id: " + id);
        }
    }
}