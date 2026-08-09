package com.sch.sasing.dto;

import com.sch.sasing.entity.Student;
import com.sch.sasing.entity.AcademicYear;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class StudentFeeDto {
    private Long id;
    private Long studentId;
    private String studentName; 
    private Student student; 
    
    private Long academicYearId;
    private String academicYearName;
    private AcademicYear academicYear; 

    private Long feeTypeId;
    private BigDecimal amount; // 🌟 حقل الرسوم الأساسية
    private BigDecimal registrationFee;
    private BigDecimal tuitionFee;
    private BigDecimal originalTuitionFee;
    private BigDecimal discountPercentage;
    private BigDecimal transportFee;
    private BigDecimal booksFee;
    private BigDecimal activitiesFee;
    private BigDecimal uniformFee;
    private BigDecimal amountDue;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private String status;
    private LocalDate dueDate;
    
    private List<InstallmentDto> installments;

    public static class InstallmentDto {
        private Integer installmentNumber;
        private BigDecimal amount;
        private BigDecimal paidAmount;       // 🌟 حقل المدفوع للقسط
        private BigDecimal remainingAmount;  // 🌟 حقل المتبقي للقسط
        private LocalDate dueDate;
        private String status;               // 🌟 حالة القسط

        // --- Installment Getters & Setters ---
        public Integer getInstallmentNumber() { return installmentNumber; }
        public void setInstallmentNumber(Integer installmentNumber) { this.installmentNumber = installmentNumber; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }

        public BigDecimal getPaidAmount() { return paidAmount; }
        public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }

        public BigDecimal getRemainingAmount() { return remainingAmount; }
        public void setRemainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; }

        public LocalDate getDueDate() { return dueDate; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Long getAcademicYearId() { return academicYearId; }
    public void setAcademicYearId(Long academicYearId) { this.academicYearId = academicYearId; }

    public String getAcademicYearName() { return academicYearName; }
    public void setAcademicYearName(String academicYearName) { this.academicYearName = academicYearName; }

    public AcademicYear getAcademicYear() { return academicYear; }
    public void setAcademicYear(AcademicYear academicYear) { this.academicYear = academicYear; }

    public Long getFeeTypeId() { return feeTypeId; }
    public void setFeeTypeId(Long feeTypeId) { this.feeTypeId = feeTypeId; }

    public BigDecimal getAmount() { return amount != null ? amount : BigDecimal.ZERO; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getRegistrationFee() { return registrationFee; }
    public void setRegistrationFee(BigDecimal registrationFee) { this.registrationFee = registrationFee; }

    public BigDecimal getTuitionFee() { return tuitionFee; }
    public void setTuitionFee(BigDecimal tuitionFee) { this.tuitionFee = tuitionFee; }

    public BigDecimal getOriginalTuitionFee() { return originalTuitionFee; }
    public void setOriginalTuitionFee(BigDecimal originalTuitionFee) { this.originalTuitionFee = originalTuitionFee; }

    public BigDecimal getDiscountPercentage() { return discountPercentage; }
    public void setDiscountPercentage(BigDecimal discountPercentage) { this.discountPercentage = discountPercentage; }

    public BigDecimal getTransportFee() { return transportFee; }
    public void setTransportFee(BigDecimal transportFee) { this.transportFee = transportFee; }

    public BigDecimal getBooksFee() { return booksFee; }
    public void setBooksFee(BigDecimal booksFee) { this.booksFee = booksFee; }

    public BigDecimal getActivitiesFee() { return activitiesFee; }
    public void setActivitiesFee(BigDecimal activitiesFee) { this.activitiesFee = activitiesFee; }

    public BigDecimal getUniformFee() { return uniformFee; }
    public void setUniformFee(BigDecimal uniformFee) { this.uniformFee = uniformFee; }

    public BigDecimal getAmountDue() { return amountDue; }
    public void setAmountDue(BigDecimal amountDue) { this.amountDue = amountDue; }

    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }

    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public void setRemainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; }

    public String getStatus() { return status; }
    public void status(String status) { this.status = status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public List<InstallmentDto> getInstallments() { return installments; }
    public void setInstallments(List<InstallmentDto> installments) { this.installments = installments; }
}