package com.sch.sasing.repository;

import com.sch.sasing.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // الدالة الأولى للبحث بالاسم الأول فقط
    List<Student> findByFirstNameContainingIgnoreCase(String firstName);

    // الدالة الثانية (التي تسببت في الخط الأحمر) للبحث بالاسمين معاً
    List<Student> findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase(String firstName, String lastName);
}