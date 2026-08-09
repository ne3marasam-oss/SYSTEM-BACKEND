package com.sch.sasing.controller;

import com.sch.sasing.entity.School;
import com.sch.sasing.service.SchoolService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@RestController
@RequestMapping("/api/schools")
public class SchoolController {
    private final SchoolService schoolService;

    public SchoolController(SchoolService schoolService) {
        this.schoolService = schoolService;
    }

    @GetMapping
    public ResponseEntity<List<School>> getAll() {
        return ResponseEntity.ok(schoolService.getAllSchools());
    }

    @GetMapping("/{id}")
    public ResponseEntity<School> getById(@PathVariable Long id) {
        return schoolService.getSchoolById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // تعديل الدالة لتقبل Multipart من الواجهة الأمامية عند إضافة مدرسة جديدة لأول مرة
    @PostMapping
    public ResponseEntity<?> save(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "address", required = false) String address,
            @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "logo", required = false) MultipartFile logoFile) {
        
        School school = new School();
        school.setName(name);
        school.setAddress(address);
        school.setPhoneNumber(phoneNumber);
        school.setEmail(email);

        if (logoFile != null && !logoFile.isEmpty()) {
            try {
                String fileName = System.currentTimeMillis() + "_" + logoFile.getOriginalFilename();
                Path uploadPath = Paths.get("uploads/");
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                Files.copy(logoFile.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                school.setLogoUrl("/uploads/" + fileName);
            } catch (IOException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("فشل رفع صورة الشعار: " + e.getMessage());
            }
        }

        School savedSchool = schoolService.saveSchool(school);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedSchool);
    }

    // نقطة نهاية لتحديث بيانات المدرسة مع رفع الشعار بمرونة تامة للحقول الاختيارية
    @PostMapping("/update-with-logo/{id}")
    public ResponseEntity<?> updateSchoolWithLogo(
            @PathVariable Long id,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "address", required = false) String address,
            @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "logo", required = false) MultipartFile logoFile) {
        
        return schoolService.getSchoolById(id).map(school -> {
            if (name != null && !name.trim().isEmpty()) {
                school.setName(name);
            }
            if (address != null) {
                school.setAddress(address);
            }
            if (phoneNumber != null) {
                school.setPhoneNumber(phoneNumber);
            }
            if (email != null) {
                school.setEmail(email);
            }

            // معالجة رفع وحفظ الشعار إذا تم إرفاقه
            if (logoFile != null && !logoFile.isEmpty()) {
                try {
                    String fileName = System.currentTimeMillis() + "_" + logoFile.getOriginalFilename();
                    Path uploadPath = Paths.get("uploads/");
                    if (!Files.exists(uploadPath)) {
                        Files.createDirectories(uploadPath);
                    }
                    Files.copy(logoFile.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                    
                    // حفظ مسار اللوجو في الكيان
                    school.setLogoUrl("/uploads/" + fileName);
                } catch (IOException e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("فشل رفع صورة الشعار: " + e.getMessage());
                }
            }

            School updatedSchool = schoolService.saveSchool(school);
            return ResponseEntity.ok(updatedSchool);
        }).orElse(ResponseEntity.notFound().build());
    }
}