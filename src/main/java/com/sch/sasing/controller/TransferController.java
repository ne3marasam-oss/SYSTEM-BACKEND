package com.sch.sasing.controller;

import com.sch.sasing.dto.TransferDto;
import com.sch.sasing.service.TransferService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
@CrossOrigin(origins = "http://localhost:3000", allowedHeaders = "*", methods = {RequestMethod.POST, RequestMethod.GET, RequestMethod.OPTIONS})
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<?> executeTransfer(@RequestBody TransferDto transferDto) {
        try {
            transferService.transferFunds(transferDto);
            return ResponseEntity.ok("تمت عملية التحويل بنجاح");
        } catch (RuntimeException e) {
            // إرسال رسالة الخطأ (مثل رصيد غير كافٍ) ليراها المستخدم في React
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("حدث خطأ غير متوقع: " + e.getMessage());
        }
    }
}