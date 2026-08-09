package com.sch.sasing.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "accounts")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // تم ربطه بـ account_name كما في قاعدة بياناتك
    @Column(name = "account_name", nullable = false)
    private String name;

    @Column(name = "account_code")
    private String accountCode;

    @Column(name = "account_type")
    private String accountType;

    @Column(name = "code")
    private String code;

    @Column(name = "type")
    private String type;

    @Column(name = "category")
    private String category = "sub";

    @Column(name = "current_balance")
    private BigDecimal currentBalance = BigDecimal.ZERO;

    @Column(name = "opening_balance")
    private BigDecimal openingBalance;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // الربط الصحيح بـ parent_id
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "parent_id")
    @JsonBackReference
    private Account parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Account> children = new ArrayList<>();

    public Account() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // إضافة هذه للفرونت إند للتعامل مع المسمى في قاعدة البيانات
    public String getAccountName() { return name; }
    public void setAccountName(String accountName) { this.name = accountName; }

    public String getAccountCode() { return accountCode; }
    public void setAccountCode(String accountCode) { this.accountCode = accountCode; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Account getParent() { return parent; }
    public void setParent(Account parent) { this.parent = parent; }

    public List<Account> getChildren() { return children; }
    public void setChildren(List<Account> children) { this.children = children; }

    public BigDecimal getCurrentBalance() { return currentBalance; }
    public void setCurrentBalance(BigDecimal currentBalance) { this.currentBalance = currentBalance; }

    public BigDecimal getOpeningBalance() { return openingBalance; }
    public void setOpeningBalance(BigDecimal openingBalance) { this.openingBalance = openingBalance; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}