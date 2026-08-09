package com.sch.sasing.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClosingRequestDto {
    private Long academicYearId;
    private LocalDateTime closingDate;
}