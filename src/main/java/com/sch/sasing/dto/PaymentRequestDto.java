package com.sch.sasing.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentRequestDto {
    private BigDecimal amount;
    private String method;
    private String notes;
}