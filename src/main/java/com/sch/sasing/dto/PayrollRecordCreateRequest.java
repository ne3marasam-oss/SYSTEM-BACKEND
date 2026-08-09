package com.sch.sasing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayrollRecordCreateRequest {

    private Long employeeId;
    private BigDecimal grossSalary;
    private BigDecimal netSalary;
    private BigDecimal deductions;
    private String paymentMethod;
    private Integer payrollMonth;
    private Integer payrollYear;
    private Integer absenceDays;
    private BigDecimal absenceDeduction;
    private BigDecimal allowance;
    private Long recordedByUserId;
    private LocalDate payrollDate;
}