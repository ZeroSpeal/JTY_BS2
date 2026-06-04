package com.jty.bs.module.system.controller;

import com.jty.bs.common.Result;
import com.jty.bs.module.system.dto.ApiConfigDTO;
import com.jty.bs.module.system.service.ApiConfigService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * Settings Controller — API configuration CRUD.
 * Requires JWT authentication (admin-only for production; currently any logged-in user).
 */
@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    @Resource
    private ApiConfigService apiConfigService;

    /** Get current API configuration (key is masked) */
    @GetMapping("/api-config")
    public Result<ApiConfigDTO> getApiConfig() {
        Map<String, String> config = apiConfigService.getAllConfig();
        ApiConfigDTO dto = new ApiConfigDTO();
        dto.setApiUrl(config.get("deepseek.api.url"));
        // Mask the key for security — only show last 4 chars
        String key = config.get("deepseek.api.key");
        if (key != null && key.length() > 4) {
            dto.setApiKey("****" + key.substring(key.length() - 4));
        } else {
            dto.setApiKey(key);
        }
        dto.setModel(config.get("deepseek.api.model"));
        return Result.success(dto);
    }

    /** Update API configuration */
    @PutMapping("/api-config")
    public Result<Void> updateApiConfig(@RequestBody ApiConfigDTO dto) {
        if (dto.getApiUrl() != null && !dto.getApiUrl().isBlank()) {
            apiConfigService.updateConfig("deepseek.api.url", dto.getApiUrl().trim());
        }
        // Only update key if user provided a non-masked value
        if (dto.getApiKey() != null && !dto.getApiKey().isBlank()
                && !dto.getApiKey().startsWith("****")) {
            apiConfigService.updateConfig("deepseek.api.key", dto.getApiKey().trim());
        }
        if (dto.getModel() != null && !dto.getModel().isBlank()) {
            apiConfigService.updateConfig("deepseek.api.model", dto.getModel().trim());
        }
        return Result.ok("API配置已更新，立即生效");
    }

    /** Get all custom system prompts */
    @GetMapping("/prompts")
    public Result<Map<String, String>> getPrompts() {
        return Result.success(apiConfigService.getAllPrompts());
    }

    /** Update custom system prompts */
    @PutMapping("/prompts")
    public Result<Void> updatePrompts(@RequestBody Map<String, String> prompts) {
        prompts.forEach((role, text) -> {
            if (text != null && !text.isBlank()) {
                apiConfigService.updateConfig("prompt." + role, text.trim());
            }
        });
        return Result.ok("Prompt已更新，立即生效");
    }
}
