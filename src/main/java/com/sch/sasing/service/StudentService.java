package com.sch.sasing.service;

import com.sch.sasing.entity.Student;
import com.sch.sasing.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    public Student saveStudent(Student student) {
        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    /**
     * تم تعديل هذه الدالة للبحث بالاسم فقط 
     * لأن حقول Grade و PaymentStatus غير موجودة في الـ Entity حالياً.
     */
    public List<Student> findStudentsByCriteria(String query) {
        if (!StringUtils.hasText(query)) {
            return studentRepository.findAll();
        }

        String[] queryParts = query.trim().split("\\s+");
        String firstName = queryParts[0];

        if (queryParts.length > 1) {
            // إذا أدخل المستخدم اسمين، نبحث بالاسم الأول والأخير
            return studentRepository.findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase(
                firstName, queryParts[1]);
        } else {
            // إذا أدخل اسماً واحداً، نبحث في الاسم الأول
            return studentRepository.findByFirstNameContainingIgnoreCase(firstName);
        }
    }
}