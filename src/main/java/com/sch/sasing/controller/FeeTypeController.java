package com.sch.sasing.controller;

import com.sch.sasing.entity.FeeType;
import com.sch.sasing.service.FeeTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/fee-types")
@CrossOrigin(origins = "http://localhost:3000") // للسماح بالاتصال من React
public class FeeTypeController {

    private final FeeTypeService feeTypeService;

    public FeeTypeController(FeeTypeService feeTypeService) {
        this.feeTypeService = feeTypeService;
    }

    @GetMapping
    public ResponseEntity<List<FeeType>> getAll() {
        return ResponseEntity.ok(feeTypeService.findAll());
    }

    @PostMapping
    public ResponseEntity<FeeType> save(@RequestBody FeeType feeType) {
        return ResponseEntity.ok(feeTypeService.save(feeType));
    }

    @GetMapping("/academic-year/{yearId}")
    public ResponseEntity<List<FeeType>> getByYear(@PathVariable Long yearId) {
        return ResponseEntity.ok(feeTypeService.getFeeTypesByAcademicYear(yearId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FeeType> updateFeeType(@PathVariable Long id, @RequestBody FeeType feeTypeDetails) {
        FeeType updated = feeTypeService.update(id, feeTypeDetails);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        feeTypeService.delete(id);
        return ResponseEntity.ok().build();
    }
}