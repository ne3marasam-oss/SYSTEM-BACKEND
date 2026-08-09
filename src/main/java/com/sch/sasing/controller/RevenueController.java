package com.sch.sasing.controller;

import com.sch.sasing.entity.RevenueView;
import com.sch.sasing.repository.RevenueViewRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@CrossOrigin(originPatterns = "http://localhost:*", allowCredentials = "true")
@RequestMapping("/api")
public class RevenueController {

    private final RevenueViewRepository revenueRepository;

    public RevenueController(RevenueViewRepository revenueRepository) {
        this.revenueRepository = revenueRepository;
    }

    @GetMapping("/payments")
    public ResponseEntity<List<RevenueView>> getPayments() {
        try {
            // استدعاء الدالة الجديدة التي تجلب PAYMENT فقط وتستبعد EXPENSE
            List<RevenueView> revenues = revenueRepository.findOnlyRevenues(); 
            
            return ResponseEntity.ok(revenues);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}