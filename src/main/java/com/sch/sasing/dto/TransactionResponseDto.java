package com.sch.sasing.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponseDto {
    private Long id;
    private BigDecimal amount;
    private LocalDateTime transactionDate;
    private String description;
    private String status;
    private String invoiceNumber;
    private LocalDateTime invoiceDate;
    private Long academicYearId;
    private String academicYearName;
    private Long debitAccountId;
    private String debitAccountName;
    private Long creditAccountId;
    private String creditAccountName;
}