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

    // In-memory cache for fast access
    private final Map<String, String> config = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        // Load from DB; if not present, use defaults
        config.put("deepseek.api.url", getOrDefault("deepseek.api.url", defaultUrl));
        config.put("deepseek.api.key", getOrDefault("deepseek.api.key", defaultKey));
        config.put("deepseek.api.model", getOrDefault("deepseek.api.model", defaultModel));
        log.info("API config loaded: url={}, model={}", maskUrl(config.get("deepseek.api.url")), config.get("deepseek.api.model"));
    }

    public String getApiUrl() {
        return config.get("deepseek.api.url");
    }

    public String getApiKey() {
        return config.get("deepseek.api.key");
    }

    public String getModel() {
        return config.get("deepseek.api.model");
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
