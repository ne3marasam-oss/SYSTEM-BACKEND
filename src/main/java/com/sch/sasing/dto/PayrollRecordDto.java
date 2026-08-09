package com.sch.sasing.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PayrollRecordDto {
    private Long id;
    private Long employeeId;
    private String employeeFullName;
    private String employeeJobTitle;
    private LocalDate payrollDate;
    private Integer payrollMonth;
    private Integer payrollYear;
    private BigDecimal basicSalary;
    private BigDecimal grossSalary;
    private BigDecimal deductions;
    private BigDecimal allowance;
    private BigDecimal absenceDeduction;
    private BigDecimal netSalary;
    private String paymentStatus;
    private String paymentMethod;
    private Long recordedByUserId;
    private LocalDateTime recordingTimestamp;
}