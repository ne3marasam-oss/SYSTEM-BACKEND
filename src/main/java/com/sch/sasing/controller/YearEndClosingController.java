package com.sch.sasing.controller;

import com.sch.sasing.dto.ClosingEntryDto;
import com.sch.sasing.service.YearEndClosingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/closing-entries")
@CrossOrigin(origins = "http://localhost:3000")
public class YearEndClosingController {
    private static final Logger logger = LoggerFactory.getLogger(YearEndClosingController.class);
    private final YearEndClosingService yearEndClosingService;

    public YearEndClosingController(YearEndClosingService yearEndClosingService) {
        this.yearEndClosingService = yearEndClosingService;
    }

    @PostMapping("/close-year/{academicYearId}")
    public ResponseEntity<?> performClosing(@PathVariable Long academicYearId,
            @RequestBody(required = false) ClosingEntryDto closingDto) {
        try {
            logger.info("بدء طلب إقفال السنة المالية للمعرف: {}", academicYearId);

            if (closingDto == null) {
                closingDto = new ClosingEntryDto();
                closingDto.setAcademicYearId(academicYearId);
                closingDto.setClosingDate(LocalDate.now());
                closingDto.setDescription("إقفال نهاية السنة - تلقائي");
            } else {
                closingDto.setAcademicYearId(academicYearId);
            }

            yearEndClosingService.closeYear(closingDto);
            return ResponseEntity.ok(Map.of("message", "تمت عملية إقفال السنة وتوليد قيود الإقفال بنجاح."));
        } catch (Exception e) {
            logger.error("خطأ أثناء تنفيذ الإقفال السنوي: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "حدث خطأ أثناء الإقفال: " + e.getMessage()));
        }
    }

    @GetMapping("/status")
    public ResponseEntity<String> checkStatus() {
        try {
            // إذا استمر الخط الأحمر هنا، تأكد من حفظ ملف YearEndClosingService.java
            boolean isClosed = yearEndClosingService.isCurrentYearClosed();
            return isClosed ? ResponseEntity.ok("السنة الأكاديمية الحالية مغلقة.")
                    : ResponseEntity.ok("السنة الأكاديمية الحالية نشطة.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("فشل التحقق.");
        }
    }
}