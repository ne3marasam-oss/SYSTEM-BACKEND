package com.sch.sasing.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ExpenseDto {
    private Long id;
    private BigDecimal amount;
    private LocalDateTime expenseDate;
    private String description;
    private String expenseCategory;
    private Long academicYearId;
    private String academicYearName;
    private Long accountId;
    private String accountName;
    private String status;
    private String invoiceNumber;
    private LocalDateTime invoiceDate;
    private String vendorName;
}