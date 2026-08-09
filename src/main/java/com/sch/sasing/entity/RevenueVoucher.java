package com.sch.sasing.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "revenue_vouchers")
public class RevenueVoucher {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "voucher_number", unique = true, nullable = false)
    private String voucherNumber;

    @Column(name = "voucher_date", nullable = false)
    private LocalDate date;

    // ربط السند بجدول شجرة الحسابات الأساسي بدلاً من رقم معرف منفصل
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(nullable = false)
    private Double amount;

    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;

    @Column(name = "payer_name")
    private String payerName;

    private String notes;

    // Getters and Setters
    public Long getId() { 
        return id; 
    }
    public void setId(Long id) { 
        this.id = id; 
    }

    public String getVoucherNumber() { 
        return voucherNumber; 
    }
    public void setVoucherNumber(String voucherNumber) { 
        this.voucherNumber = voucherNumber; 
    }

    public LocalDate getDate() { 
        return date; 
    }
    public void setDate(LocalDate date) { 
        this.date = date; 
    }

    public Account getAccount() { 
        return account; 
    }
    public void setAccount(Account account) { 
        this.account = account; 
    }

    public Double getAmount() { 
        return amount; 
    }
    public void setAmount(Double amount) { 
        this.amount = amount; 
    }

    public String getPaymentMethod() { 
        return paymentMethod; 
    }
    public void setPaymentMethod(String paymentMethod) { 
        this.paymentMethod = paymentMethod; 
    }

    public String getPayerName() { 
        return payerName; 
    }
    public void setPayerName(String payerName) { 
        this.payerName = payerName; 
    }

    public String getNotes() { 
        return notes; 
    }
    public void setNotes(String notes) { 
        this.notes = notes; 
    }
}