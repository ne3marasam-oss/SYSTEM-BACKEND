package com.sch.sasing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentFeeResponseDto {

    private Long id;
    private String studentFullName;
    private String feeTypeName;
    private String academicYearName;
    private BigDecimal baseAmount;
    private BigDecimal discountPercentage;
    private BigDecimal amountDue;
    private BigDecimal amountPaid;
    private BigDecimal remainingAmount;
    private LocalDate dueDate;
    private String status;
    
    // أضف هذا السطر هنا:
    private List<StudentFeeInstallmentResponseDto> installments;
}