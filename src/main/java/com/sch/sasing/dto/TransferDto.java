package com.sch.sasing.dto;

import java.math.BigDecimal;

public class TransferDto {
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
    private String description;
    // الحقل الجديد لحل مشكلة قيد اليومية
    private Long academicYearId; 

    // Constructor فارغ
    public TransferDto() {}

    // --- Getters & Setters ---

    public Long getFromAccountId() {
        return fromAccountId;
    }

    public void setFromAccountId(Long fromAccountId) {
        this.fromAccountId = fromAccountId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public void setToAccountId(Long toAccountId) {
        this.toAccountId = toAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // الـ Getter والـ Setter الجديدين
    public Long getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(Long academicYearId) {
        this.academicYearId = academicYearId;
    }
}