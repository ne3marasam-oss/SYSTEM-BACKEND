package com.sch.sasing.service;

import com.sch.sasing.entity.School;
import com.sch.sasing.repository.SchoolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class SchoolService {
    @Autowired
    private SchoolRepository schoolRepository;

    public List<School> getAllSchools() {
        return schoolRepository.findAll();
    }

    public Optional<School> getSchoolById(Long id) {
        return schoolRepository.findById(id);
    }

    public School saveSchool(School school) {
        return schoolRepository.save(school);
    }

    public void deleteSchool(Long id) {
        schoolRepository.deleteById(id);
    }
    // دالة للحصول على بيانات المدرسة الأساسية (الشعار، الاسم، إلخ)
    public School getMainSchool() {
        return schoolRepository.findAll().stream().findFirst().orElse(null);
    }
}