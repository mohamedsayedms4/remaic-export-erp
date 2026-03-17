package com.erp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;

@Configuration
@EnableRedisRepositories(basePackages = "com.erp.repository.redis")
public class RedisSearchConfig {
    // Standard Redis repositories will use the auto-configured ConnectionFactory
}
