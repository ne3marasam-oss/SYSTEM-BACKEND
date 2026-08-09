package com.sch.sasing.controller;

import com.sch.sasing.service.TrialBalanceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/trial-balance-report")
@CrossOrigin(origins = "http://localhost:3000") // للسماح لـ React بالاتصال
public class TrialBalanceController {
    private final TrialBalanceService trialBalanceService;

    public TrialBalanceController(TrialBalanceService trialBalanceService) {
        this.trialBalanceService = trialBalanceService;
    }

    @GetMapping
    public ResponseEntity<?> getTrialBalance(
            @RequestParam(required = false) Long academicYearId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            // توفير قيم افتراضية إذا كانت فارغة لمنع الخطأ 400
            LocalDate start = (startDate != null) ? startDate : LocalDate.now().withDayOfYear(1);
            LocalDate end = (endDate != null) ? endDate : LocalDate.now();

            return ResponseEntity.ok(trialBalanceService.getTrialBalanceData(academicYearId, start, end));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("خطأ في البيانات المرسلة: " + e.getMessage());
        }
    }
}