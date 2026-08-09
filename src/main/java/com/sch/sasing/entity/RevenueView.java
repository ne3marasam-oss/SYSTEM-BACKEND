package com.sch.sasing.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "journal_entries") // يقرأ من نفس الجدول
public class RevenueView {

    @Id
    private Long id;

    @Column(name = "entry_date")
    private LocalDateTime entryDate;

    private String description;

    @Column(precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "transaction_type")
    private String transactionType;

  

@JsonProperty("studentFullName")
public String getStudentFullName() {
    if (description != null && description.contains("الطالب:")) {
        return description.split("الطالب:")[1].trim();
    }
    return "مصروف عام / غير معرف";
}

    @JsonProperty("feeTypeName")
    public String getFeeTypeName() {
        return transactionType;
    }

    @JsonProperty("amount")
    public BigDecimal getAmount() {
        return amount;
    }

    @JsonProperty("academicYearName")
    public String getAcademicYearName() {
        return "2023-2024";
    } // أو أي قيمة افتراضية

    // Getters الأساسية لـ JPA
    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }


    @JsonProperty("paymentDate")
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
public LocalDateTime getPaymentDate() {
    return entryDate;
}
}