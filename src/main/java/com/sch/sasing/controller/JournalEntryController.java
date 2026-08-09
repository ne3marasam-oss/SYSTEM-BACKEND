package com.sch.sasing.controller;

import com.sch.sasing.dto.GeneralLedgerEntryDto;
import com.sch.sasing.entity.JournalEntry;
import com.sch.sasing.service.JournalEntryService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/journal-entries")
@CrossOrigin(origins = "http://localhost:3000") // للسماح لـ React بالوصول للسيرفر
public class JournalEntryController {

    private final JournalEntryService journalEntryService;

    // حقن الخدمة عن طريق الـ Constructor (أفضل ممارسة)
    public JournalEntryController(JournalEntryService journalEntryService) {
        this.journalEntryService = journalEntryService;
    }

    /**
     * ✅ دالة البحث المتقدم
     * تستخدم للفلترة حسب السنة الدراسية أو التاريخ
     */
    @GetMapping("/search")
    public ResponseEntity<List<JournalEntry>> searchEntries(
            @RequestParam(name = "academicYearId", required = false) Long academicYearId,
            @RequestParam(name = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(name = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        List<JournalEntry> results = journalEntryService.searchEntries(academicYearId, startDate, endDate);
        return ResponseEntity.ok(results);
    }

    /**
     * ✅ جلب كافة القيود مرتبة تنازلياً (للعرض في الجدول الرئيسي)
     */
    @GetMapping
    public ResponseEntity<List<JournalEntry>> getAll() {
        return ResponseEntity.ok(journalEntryService.findAllOrderByDate());
    }

    /**
     * ✅ دالة دفتر الأستاذ العام لحساب معين
     * هذا الرابط هو الذي تطلبه صفحة GeneralLedgerPage.js في React
     */
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<GeneralLedgerEntryDto>> getLedgerByAccount(@PathVariable Long accountId) {
        // استدعاء الدالة المصلحة في الـ Service التي تحسب المدين والدائن والرصيد
        List<GeneralLedgerEntryDto> entries = journalEntryService.getGeneralLedgerReport(accountId);
        return ResponseEntity.ok(entries);
    }
}