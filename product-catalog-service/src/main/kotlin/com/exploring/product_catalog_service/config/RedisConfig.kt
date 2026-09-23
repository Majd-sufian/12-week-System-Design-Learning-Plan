package com.exploring.product_catalog_service.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.serializer.RedisSerializer

@Configuration
class RedisConfig {

    @Bean
    fun redisTemplate(connectionFactory: RedisConnectionFactory): RedisTemplate<String, Any> {
        val template = RedisTemplate<String, Any>()
        template.connectionFactory = connectionFactory

        // Keys stored as strings (e.g., "product:123")
        template.keySerializer = RedisSerializer.string()
        template.hashKeySerializer = RedisSerializer.string()

        // Values stored as JSON
        template.valueSerializer = RedisSerializer.json()
        template.hashValueSerializer = RedisSerializer.json()

        return template
    }
}
