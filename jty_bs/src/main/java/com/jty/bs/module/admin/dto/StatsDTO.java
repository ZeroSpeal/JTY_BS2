package com.jty.bs.module.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Single date statistics data point for ECharts.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatsDTO {

    /** Date string in "yyyy-MM-dd" format */
    private String date;

    /** Count for that date */
    private Long count;
}
