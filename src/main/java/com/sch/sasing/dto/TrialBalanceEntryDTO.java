package com.sch.sasing.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TrialBalanceEntryDTO {
    private String accountCode;
    private String accountName;
    private BigDecimal debitBalance;
    private BigDecimal creditBalance;

    // Constructor للتعامل مع الاستعلامات المباشرة من قاعدة البيانات
    public TrialBalanceEntryDTO(String accountCode, String accountName, 
                               BigDecimal debitBalance, BigDecimal creditBalance) {
        this.accountCode = accountCode;
        this.accountName = accountName;
        this.debitBalance = debitBalance;
        this.creditBalance = creditBalance;
    }
}