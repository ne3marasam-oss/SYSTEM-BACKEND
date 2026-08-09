package com.sch.sasing.controller;

import com.sch.sasing.entity.Student;
import com.sch.sasing.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // أضف هذه الدالة أو حدثها في StudentController.java
@PutMapping("/{id}")
public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student studentDetails) {
    return studentService.getStudentById(id)
            .map(student -> {
                student.setFirstName(studentDetails.getFirstName());
                student.setLastName(studentDetails.getLastName());
                student.setDateOfBirth(studentDetails.getDateOfBirth());
                student.setGender(studentDetails.getGender());
                student.setAddress(studentDetails.getAddress());
                student.setPhoneNumber(studentDetails.getPhoneNumber());
                student.setAcademicYearId(studentDetails.getAcademicYearId());
                return ResponseEntity.ok(studentService.saveStudent(student));
            })
            .orElse(ResponseEntity.notFound().build());
}

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
        // تأكد أن getAllStudents() موجودة في الـ Service
    }

    @GetMapping("/search")
    public ResponseEntity<List<Student>> search(
            @RequestParam(required = false) String name) {
        // قمنا بحذف code و phone لأنهما غير موجودين في الـ Entity والـ Service
        return ResponseEntity.ok(studentService.findStudentsByCriteria(name));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable Long id) {
        return studentService.getStudentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
    try {
        studentService.deleteStudent(id); // تأكد من وجود هذه الدالة في الـ Service
        return ResponseEntity.noContent().build();
    } catch (Exception e) {
        // إذا كان الطالب مرتبطة به بيانات أخرى (رسوم/درجات) قد يفشل الحذف
        return ResponseEntity.status(HttpStatus.CONFLICT).build(); 
    }
}

    @PostMapping
    public ResponseEntity<Student> save(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.saveStudent(student));
    }
}