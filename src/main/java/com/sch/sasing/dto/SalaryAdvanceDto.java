package com.sch.sasing.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class SalaryAdvanceDto {
    private Long id;
    private Long employeeId;
    private String employeeFullName; // للعرض فقط في الجداول
    private BigDecimal amount;
    private String description;
    private LocalDate advanceDate;

    // تعديل: تحويلها إلى Integer لتطابق الـ Repository والـ Service
    private Integer deductionMonth;
    private Integer deductionYear;

    private LocalDateTime recordingTimestamp;
}