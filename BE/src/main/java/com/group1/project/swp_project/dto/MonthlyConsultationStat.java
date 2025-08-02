package com.group1.project.swp_project.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MonthlyConsultationStat {
    private String month;
    private long total;
}
