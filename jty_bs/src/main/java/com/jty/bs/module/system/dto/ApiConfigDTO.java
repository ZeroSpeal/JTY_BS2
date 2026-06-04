package com.jty.bs.module.system.dto;

import lombok.Data;

/**
 * DTO for API configuration — used by frontend settings dialog.
 */
@Data
public class ApiConfigDTO {

    private String apiUrl;
    private String apiKey;
    private String model;
}
