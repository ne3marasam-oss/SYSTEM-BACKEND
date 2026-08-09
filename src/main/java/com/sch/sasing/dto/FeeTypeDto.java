package com.sch.sasing.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class FeeTypeDto {
    private Long id;
    private String feeName;
    private String description;
    private BigDecimal amount;
    private Boolean isActive;
    private Long academicYearId;
    private String academicYearName;
}