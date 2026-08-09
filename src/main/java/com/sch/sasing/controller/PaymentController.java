package com.sch.sasing.controller;

import com.sch.sasing.dto.PaymentDto;
import com.sch.sasing.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<?> processPayment(@RequestBody PaymentDto paymentDto) {
        logger.info("Received payment request for student fee ID: {}", paymentDto.getStudentFeeId());
        return ResponseEntity.ok(paymentService.processPayment(paymentDto));
    }

    @GetMapping("/student-fee/{id}")
    public ResponseEntity<?> getPaymentsByFeeId(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPaymentsByStudentFeeId(id));
    }
}