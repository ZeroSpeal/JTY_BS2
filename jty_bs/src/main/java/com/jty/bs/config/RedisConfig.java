package com.jty.bs.config;

import org.springframework.context.annotation.Configuration;

/**
 * Redis cache configuration — STUB.
 * To enable Redis caching:
 * 1. Uncomment the spring-boot-starter-data-redis dependency in pom.xml
 * 2. Uncomment the spring.redis section in application.yml
 * 3. Uncomment the @Bean methods below
 * 4. Add @Cacheable / @CacheEvict annotations on service methods
 *
 * Example usage after enabling:
 *   @Cacheable(value = "user", key = "#userId")
 *   public User getProfile(Long userId) { ... }
 *
 *   @CacheEvict(value = "user", key = "#userId")
 *   public void updateProfile(Long userId, ProfileDTO dto) { ... }
 */
@Configuration
public class RedisConfig {

    // Uncomment when Redis dependency is added:
    //
    // @Bean
    // public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
    //     RedisTemplate<String, Object> template = new RedisTemplate<>();
    //     template.setConnectionFactory(factory);
    //     template.setKeySerializer(new StringRedisSerializer());
    //     template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
    //     template.setHashKeySerializer(new StringRedisSerializer());
    //     template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
    //     template.afterPropertiesSet();
    //     return template;
    // }
    //
    // @Bean
    // public CacheManager cacheManager(RedisConnectionFactory factory) {
    //     RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
    //             .entryTtl(Duration.ofMinutes(30))
    //             .serializeKeysWith(RedisSerializationContext.SerializationPair
    //                     .fromSerializer(new StringRedisSerializer()))
    //             .serializeValuesWith(RedisSerializationContext.SerializationPair
    //                     .fromSerializer(new GenericJackson2JsonRedisSerializer()));
    //     return RedisCacheManager.builder(factory).cacheDefaults(config).build();
    // }
}
