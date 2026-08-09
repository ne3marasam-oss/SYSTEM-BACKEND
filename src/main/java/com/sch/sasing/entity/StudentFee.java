package com.sch.sasing.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "student_fees")
public class StudentFee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id")
    @JsonIgnoreProperties({ "hibernateLazyInitializer", "handler", "studentFees" })
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "academic_year_id")
    @JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
    private AcademicYear academicYear;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fee_type_id")
    @JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
    private FeeType feeType;

    // الحقول المالية الأساسية
    @Column(precision = 10, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO; 

    @Column(precision = 10, scale = 2)
    private BigDecimal tuitionFee = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal registrationFee = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal booksFee = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal transportFee = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal activitiesFee = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal uniformFee = BigDecimal.ZERO; 

    @Column(precision = 5, scale = 2)
    private BigDecimal discountPercentage = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal discount = BigDecimal.ZERO;

    // الحقول المالية التراكمية
    @Column(precision = 10, scale = 2)
    private BigDecimal amountDue = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal totalAllocatedAmount = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal remainingAmount = BigDecimal.ZERO;

    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    private StudentFeeStatus status;

    // علاقة الأقساط المرتبطة برسوم الطالب
    @JsonManagedReference
    @OneToMany(mappedBy = "studentFee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StudentFeeInstallment> installments = new ArrayList<>();

    public void calculateTotals() {
        // حساب وتحديث المتبقي العام تلقائياً لضمان دقة الأرقام
        if (this.amountDue != null && this.paidAmount != null) {
            this.remainingAmount = this.amountDue.subtract(this.paidAmount);
        } else if (this.amount != null && this.paidAmount != null) {
            this.remainingAmount = this.amount.subtract(this.paidAmount);
        }
    }

    // --- الـ Getters والـ Setters ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public AcademicYear getAcademicYear() { return academicYear; }
    public void setAcademicYear(AcademicYear academicYear) { this.academicYear = academicYear; }

    public FeeType getFeeType() { return feeType; }
    public void setFeeType(FeeType feeType) { this.feeType = feeType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getTuitionFee() { return tuitionFee; }
    public void setTuitionFee(BigDecimal tuitionFee) { this.tuitionFee = tuitionFee; }

    public BigDecimal getRegistrationFee() { return registrationFee; }
    public void setRegistrationFee(BigDecimal registrationFee) { this.registrationFee = registrationFee; }

    public BigDecimal getBooksFee() { return booksFee; }
    public void setBooksFee(BigDecimal booksFee) { this.booksFee = booksFee; }

    public BigDecimal getTransportFee() { return transportFee; }
    public void setTransportFee(BigDecimal transportFee) { this.transportFee = transportFee; }

    public BigDecimal getActivitiesFee() { return activitiesFee; }
    public void setActivitiesFee(BigDecimal activitiesFee) { this.activitiesFee = activitiesFee; }

    public BigDecimal getUniformFee() { return uniformFee != null ? uniformFee : BigDecimal.ZERO; }
    public void setUniformFee(BigDecimal uniformFee) { this.uniformFee = uniformFee; }

    public BigDecimal getDiscountPercentage() { return discountPercentage; }
    public void setDiscountPercentage(BigDecimal discountPercentage) { this.discountPercentage = discountPercentage; }

    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) { this.discount = discount; }

    public BigDecimal getAmountDue() { return amountDue; }
    public void setAmountDue(BigDecimal amountDue) { this.amountDue = amountDue; }

    public BigDecimal getTotalAllocatedAmount() { return totalAllocatedAmount; }
    public void setTotalAllocatedAmount(BigDecimal totalAllocatedAmount) { this.totalAllocatedAmount = totalAllocatedAmount; }

    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }

    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public void setRemainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public StudentFeeStatus getStatus() { return status; }
    public void setStatus(StudentFeeStatus status) { this.status = status; }

    public List<StudentFeeInstallment> getInstallments() { return installments; }
    public void setInstallments(List<StudentFeeInstallment> installments) { this.installments = installments; }
}