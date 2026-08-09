package com.sch.sasing.controller;

import com.sch.sasing.entity.SalaryAdvance;
import com.sch.sasing.service.SalaryAdvanceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/salary-advances")
public class SalaryAdvanceController {
    private final SalaryAdvanceService salaryAdvanceService;

    public SalaryAdvanceController(SalaryAdvanceService salaryAdvanceService) {
        this.salaryAdvanceService = salaryAdvanceService;
    }

    @PostMapping
    public ResponseEntity<Object> save(@RequestBody SalaryAdvance salaryAdvance) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(salaryAdvanceService.save(salaryAdvance));
        } catch (Exception e) {
            e.printStackTrace(); // هذا سيطبع سبب الـ 500 بالتفصيل في السيرفر
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("message", "خطأ في السيرفر: " + e.getMessage()));
        }
    }

    @GetMapping
    public List<SalaryAdvance> getAll() {
        return salaryAdvanceService.getAllSalaryAdvances();
    }

    @GetMapping("/employee/{employeeId}/month/{month}/year/{year}")
    public List<SalaryAdvance> getAdvancesForEmployee(
            @PathVariable Long employeeId,
            @PathVariable Integer month,
            @PathVariable Integer year) {
        return salaryAdvanceService.findByEmployeeAndDeductionMonth(employeeId, month, year);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> cancelAdvance(@PathVariable Long id) {
        try {
            salaryAdvanceService.cancelAdvance(id);
            return ResponseEntity.ok(Collections.singletonMap("message", "تم إلغاء السلفة وعمل القيد العكسي بنجاح"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("message", "خطأ أثناء إلغاء السلفة: " + e.getMessage()));
        }
    }
}