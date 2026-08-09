package com.sch.sasing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InstallmentDto {
    private Integer installmentNumber; // رقم القسط (1، 2، 3...)
    private BigDecimal amount;         // مبلغ القسط
    private LocalDate dueDate;         // تاريخ استحقاق القسط

    public InstallmentDto() {}

    // --- Getters and Setters ---
    public Integer getInstallmentNumber() {
        return installmentNumber;
    }

    public void setInstallmentNumber(Integer installmentNumber) {
        this.installmentNumber = installmentNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}