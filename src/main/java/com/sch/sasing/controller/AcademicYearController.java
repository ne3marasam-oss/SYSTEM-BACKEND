package com.sch.sasing.controller;

import com.sch.sasing.entity.AcademicYear;
import com.sch.sasing.service.AcademicYearService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/academic-years")
@CrossOrigin(origins = "http://localhost:3000") // لضمان عدم حدوث خطأ CORS مع React
public class AcademicYearController {

    private final AcademicYearService academicYearService;

    public AcademicYearController(AcademicYearService academicYearService) {
        this.academicYearService = academicYearService;
    }

    // --- الدالة الجديدة المضافة لحل مشكلة "السنة الأكاديمية غير محددة" في React ---
    @GetMapping("/active")
    public ResponseEntity<AcademicYear> getActiveYear() {
        return academicYearService.findActiveYear()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 1. جلب كل السنوات
    @GetMapping
    public List<AcademicYear> getAll() {
        return academicYearService.findAll();
    }

    // 2. حفظ سنة جديدة
    @PostMapping
    public ResponseEntity<AcademicYear> save(@RequestBody AcademicYear academicYear) {
        return ResponseEntity.status(HttpStatus.CREATED).body(academicYearService.save(academicYear));
    }

    // 3. تحديث سنة موجودة
    @PutMapping("/{id}")
    public ResponseEntity<AcademicYear> update(@PathVariable Long id, @RequestBody AcademicYear academicYear) {
        academicYear.setId(id);
        return ResponseEntity.ok(academicYearService.save(academicYear));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicYear> getById(@PathVariable Long id) {
        return academicYearService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 4. حذف سنة
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        academicYearService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}