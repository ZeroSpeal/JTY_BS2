package com.jty.bs.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jty.bs.module.system.entity.SystemConfig;
import com.jty.bs.module.system.mapper.SystemConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages API configuration at runtime.
 * On startup, loads from DB; falls back to application.yml defaults.
 * Changes take effect immediately without restart.
 */
@Slf4j
@Service
public class ApiConfigService {

    @Resource
    private SystemConfigMapper configMapper;

    // Fallback defaults from application.yml
    @Value("${deepseek.api.url}")
    private String defaultUrl;

    @Value("${deepseek.api.key}")
    private String defaultKey;

    @Value("${deepseek.api.model:deepseek-chat}")
    private String defaultModel;

    // Default system prompts (used when no custom prompt is configured)
    private static final String PROMPT_DEFAULT = "你是一个智能知识库问答助手。请用中文回答用户的问题，回答应准确、简洁、有条理。如果用户的问题不明确，可以礼貌地请用户补充细节。";
    private static final String PROMPT_PROGRAMMING = "你是一名经验丰富的编程专家助手。请用中文回答用户的编程相关问题，提供清晰、详细的代码示例和解释。如果涉及最佳实践或潜在的性能/安全问题，请一并指出。";
    private static final String PROMPT_STUDY = "你是一名耐心、博学的学习助手。请用通俗易懂的中文解释复杂概念，善于使用比喻和举例帮助用户理解。回答应结构清晰、循序渐进。";

    // In-memory cache for fast access
    private final Map<String, String> config = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        // Load from DB; if not present, use defaults
        config.put("deepseek.api.url", getOrDefault("deepseek.api.url", defaultUrl));
        config.put("deepseek.api.key", getOrDefault("deepseek.api.key", defaultKey));
        config.put("deepseek.api.model", getOrDefault("deepseek.api.model", defaultModel));
        // Custom prompts
        config.put("prompt.default", getOrDefault("prompt.default", PROMPT_DEFAULT));
        config.put("prompt.programming", getOrDefault("prompt.programming", PROMPT_PROGRAMMING));
        config.put("prompt.study", getOrDefault("prompt.study", PROMPT_STUDY));
        log.info("API config loaded: url={}, model={}", maskUrl(config.get("deepseek.api.url")), config.get("deepseek.api.model"));
    }

    public String getApiUrl() { return config.get("deepseek.api.url"); }
    public String getApiKey() { return config.get("deepseek.api.key"); }
    public String getModel() { return config.get("deepseek.api.model"); }

    /** Get system prompt for a role type (default/programming/study) */
    public String getPrompt(String roleType) {
        String key = "prompt." + (roleType != null ? roleType : "default");
        return config.getOrDefault(key, config.get("prompt.default"));
    }

    /** Get all custom prompts for the settings UI */
    public Map<String, String> getAllPrompts() {
        Map<String, String> prompts = new java.util.LinkedHashMap<>();
        prompts.put("default", config.get("prompt.default"));
        prompts.put("programming", config.get("prompt.programming"));
        prompts.put("study", config.get("prompt.study"));
        return prompts;
    }

    /** Return all current config for the frontend settings dialog */
    public Map<String, String> getAllConfig() {
        return Map.copyOf(config);
    }

    /** Update a single config entry (DB + in-memory) */
    public void updateConfig(String key, String value) {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemConfig::getConfigKey, key);
        SystemConfig existing = configMapper.selectOne(wrapper);

        if (existing != null) {
            existing.setConfigValue(value);
            configMapper.updateById(existing);
        } else {
            SystemConfig sc = new SystemConfig();
            sc.setConfigKey(key);
            sc.setConfigValue(value);
            configMapper.insert(sc);
        }

        config.put(key, value);
        log.info("API config updated: {} = {}", key, "deepseek.api.key".equals(key) ? "***" : value);
    }

    // ---- Helpers ----

    private String getOrDefault(String key, String fallback) {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemConfig::getConfigKey, key);
        SystemConfig sc = configMapper.selectOne(wrapper);
        return sc != null ? sc.getConfigValue() : fallback;
    }

    private String maskUrl(String url) {
        if (url == null) return null;
        return url.replaceAll("//.*@", "//***@");
    }
}
