package com.sch.sasing.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "payroll_records")
public class PayrollRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "employee_id")
    @JsonIgnoreProperties({ "payrolls", "loans" })
    private Employee employee;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate payrollDate;

    private Integer payrollMonth;
    private Integer payrollYear;

    private BigDecimal basicSalary;
    private BigDecimal grossSalary;
    private BigDecimal deductions;
    private BigDecimal advancesDeducted;
    private BigDecimal allowance;
    private BigDecimal netSalary;

    private String paymentStatus;
    private String paymentMethod;
    private Integer absenceDays;
    private BigDecimal absenceDeduction;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate paymentDate;

    private Long recordedByUserId;
    private LocalDateTime recordingTimestamp;

    // --- Constructor ---
    public PayrollRecord() {
    }

    @PrePersist
    protected void onCreate() {
        this.recordingTimestamp = LocalDateTime.now();
    }

    // --- Getters & Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Employee getEmployee() {
        return employee;
    }

    // تم تعديل هذا الـ Setter ليدعم استقبال الكائن أو رقم الـ ID أو خريطة البيانات بمرونة تامة
    public void setEmployee(Object employeeObj) {
        if (employeeObj instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) employeeObj;
            if (map.containsKey("id")) {
                Long id = ((Number) map.get("id")).longValue();
                this.employee = new Employee();
                this.employee.setId(id);
            }
        } else if (employeeObj instanceof Number) {
            Long id = ((Number) employeeObj).longValue();
            this.employee = new Employee();
            this.employee.setId(id);
        } else if (employeeObj instanceof Employee) {
            this.employee = (Employee) employeeObj;
        }
    }

    public LocalDate getPayrollDate() {
        return payrollDate;
    }

    public void setPayrollDate(LocalDate payrollDate) {
        this.payrollDate = payrollDate;
    }

    public Integer getPayrollMonth() {
        return payrollMonth;
    }

    public void setPayrollMonth(Integer payrollMonth) {
        this.payrollMonth = payrollMonth;
    }

    public Integer getPayrollYear() {
        return payrollYear;
    }

    public void setPayrollYear(Integer payrollYear) {
        this.payrollYear = payrollYear;
    }

    public BigDecimal getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(BigDecimal basicSalary) {
        this.basicSalary = basicSalary;
    }

    public BigDecimal getGrossSalary() {
        return grossSalary;
    }

    public void setGrossSalary(BigDecimal grossSalary) {
        this.grossSalary = grossSalary;
    }

    public BigDecimal getDeductions() {
        return deductions;
    }

    public void setDeductions(BigDecimal deductions) {
        this.deductions = deductions;
    }

    public BigDecimal getAdvancesDeducted() {
        return advancesDeducted;
    }

    public void setAdvancesDeducted(BigDecimal advancesDeducted) {
        this.advancesDeducted = advancesDeducted;
    }

    public BigDecimal getAllowance() {
        return allowance;
    }

    public void setAllowance(BigDecimal allowance) {
        this.allowance = allowance;
    }

    public BigDecimal getNetSalary() {
        return netSalary;
    }

    public void setNetSalary(BigDecimal netSalary) {
        this.netSalary = netSalary;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Integer getAbsenceDays() {
        return absenceDays;
    }

    public void setAbsenceDays(Integer absenceDays) {
        this.absenceDays = absenceDays;
    }

    public BigDecimal getAbsenceDeduction() {
        return absenceDeduction;
    }

    public void setAbsenceDeduction(BigDecimal absenceDeduction) {
        this.absenceDeduction = absenceDeduction;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public Long getRecordedByUserId() {
        return recordedByUserId;
    }

    public void setRecordedByUserId(Long recordedByUserId) {
        this.recordedByUserId = recordedByUserId;
    }

    public LocalDateTime getRecordingTimestamp() {
        return recordingTimestamp;
    }

    public void setRecordingTimestamp(LocalDateTime recordingTimestamp) {
        this.recordingTimestamp = recordingTimestamp;
    }
}