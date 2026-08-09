package com.sch.sasing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FinancialSummaryReportDTO {
    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netBalance;
    private LocalDate startDate;
    private LocalDate endDate;

    // الدوال اليدوية (Getters & Setters) لإزالة الخطوط الحمراء
    public void setTotalIncome(BigDecimal totalIncome) { this.totalIncome = totalIncome; }
    public void setTotalExpenses(BigDecimal totalExpenses) { this.totalExpenses = totalExpenses; }
    public void setNetBalance(BigDecimal netBalance) { this.netBalance = netBalance; }
    
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getTotalIncome() { return totalIncome; }
    public BigDecimal getTotalExpenses() { return totalExpenses; }
    public BigDecimal getNetBalance() { return netBalance; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
}