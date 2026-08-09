package com.sch.sasing.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InvoiceRequestDto {
    private String invoiceNumber;
    private String description;
    private LocalDateTime invoiceDate;
}