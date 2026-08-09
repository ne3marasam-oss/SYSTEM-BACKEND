package com.sch.sasing.dto;

import java.math.BigDecimal;

public class PaymentDto {
    private Long studentFeeId;
    private BigDecimal amount;
    private String paymentMethod;
    private String referenceNumber; // تأكد من وجود هذا الحقل
    private Long bankAccountId;     // تأكد من وجود هذا الحقل
    private Integer installmentNumber; // الحقل الجديد لتحديد القسط المراد دفعه

    // --- إضافة الدوال يدوياً لكي يراها الـ PaymentService ---

    public Long getStudentFeeId() { return studentFeeId; }
    public void setStudentFeeId(Long studentFeeId) { this.studentFeeId = studentFeeId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public Long getBankAccountId() { return bankAccountId; }
    public void setBankAccountId(Long bankAccountId) { this.bankAccountId = bankAccountId; }

    public Integer getInstallmentNumber() { return installmentNumber; }
    public void setInstallmentNumber(Integer installmentNumber) { this.installmentNumber = installmentNumber; }

    // منشئ فارغ
    public PaymentDto() {}
}