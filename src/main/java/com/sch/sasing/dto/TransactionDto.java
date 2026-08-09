package com.sch.sasing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDto {

    private Long id;
    private BigDecimal amount;
    private LocalDateTime transactionDate;
    private String description;
    private Long academicYearId;
    private Long debitAccountId;
    private Long creditAccountId;
    private Long paymentId;
    private Long expenseId;
    private String status;
}