package com.sch.sasing.controller;

import com.sch.sasing.service.BackupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/backup")
public class BackupController {

    @Autowired
    private BackupService backupService;

    @PostMapping("/create")
    public ResponseEntity<String> createBackup() { // حذفنا fileName لأنه لا يدعم وسائط في الخدمة
        try {
            // استدعاء الدالة بدون وسائط كما تطلبها الخدمة
            String path = backupService.createBackup();
            return ResponseEntity.ok("تم إنشاء النسخة الاحتياطية بنجاح في المسار: " + path);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("فشل في إنشاء النسخة الاحتياطية: " + e.getMessage());
        }
    }

    @PostMapping("/restore")
    public ResponseEntity<String> restoreBackup(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("الرجاء اختيار ملف للنسخة الاحتياطية.");
        }

        try {
            backupService.restoreBackup(file);
            return ResponseEntity.ok("تمت استعادة البيانات بنجاح من الملف: " + file.getOriginalFilename());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("فشل في استعادة البيانات: " + e.getMessage());
        }
    }
}