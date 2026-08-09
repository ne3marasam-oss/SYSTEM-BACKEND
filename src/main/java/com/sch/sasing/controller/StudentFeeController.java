package com.sch.sasing.controller;

import com.sch.sasing.dto.StudentFeeDto;
import com.sch.sasing.service.StudentFeeService;
import com.sch.sasing.service.JournalEntryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RestController
@RequestMapping("/api/student-fees")
@CrossOrigin(origins = "http://localhost:3000")
public class StudentFeeController {

    private final StudentFeeService studentFeeService;
    private final JournalEntryService journalEntryService;

    public StudentFeeController(StudentFeeService studentFeeService, JournalEntryService journalEntryService) {
        this.studentFeeService = studentFeeService;
        this.journalEntryService = journalEntryService;
    }

    @GetMapping
    public ResponseEntity<List<StudentFeeDto>> getAll() {
        // 🌟 تم التعديل لإرجاع DTO بدلاً من Entity لمنع خطأ الـ JSON وقطع الاتصال
        return ResponseEntity.ok(studentFeeService.getAllStudentFeesAsDtos());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> createStudentFee(@RequestBody StudentFeeDto studentFeeDto) {
        try {
            StudentFeeDto savedFeeDto = studentFeeService.saveStudentFeeAsDto(studentFeeDto);
            return new ResponseEntity<>(savedFeeDto, HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("خطأ في السيرفر: " + e.getMessage());
        }
    }
}