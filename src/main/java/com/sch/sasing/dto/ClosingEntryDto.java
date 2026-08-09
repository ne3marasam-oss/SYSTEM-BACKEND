package com.sch.sasing.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ClosingEntryDto {
    private Long academicYearId;
    private LocalDate closingDate;
    private String description;
}