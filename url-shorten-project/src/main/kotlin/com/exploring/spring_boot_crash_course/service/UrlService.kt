package com.exploring.spring_boot_crash_course.service

import com.exploring.spring_boot_crash_course.dto.RedirectToOriginalResponse
import com.exploring.spring_boot_crash_course.dto.UrlShortenRequest
import com.exploring.spring_boot_crash_course.entity.UrlMapping
import com.exploring.spring_boot_crash_course.repository.UrlMappingRepository
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration

@Service
class UrlService(
    private val repository: UrlMappingRepository,
    private val redisTemplate: RedisTemplate<String, Any>,
    private val asyncService: AsyncAnalyticsService
) {
    fun shortenUrl(request: UrlShortenRequest): UrlMapping {
        // Business logic goes here
        val shortCode = generateShortCode()

        val mapping = UrlMapping(
            shortUrl = shortCode,
            originalUrl = request.originalUrl,
            redirectCount = 0
        )

        return repository.save(mapping)
    }

    fun redirectToOriginal(shortUrl: String): RedirectToOriginalResponse {
        // update redirect count in DB
        val mapping = repository.findByShortUrl(shortUrl)
            .orElseThrow { IllegalArgumentException("Short URL not found") }
        asyncService.incrementCounter(shortUrl)

        // try to find cache
        val cacheKey = "url:${shortUrl}"
        val cached = redisTemplate.opsForValue().get(cacheKey)

        if (cached != null) {
            println("✅ Cache HIT for: $shortUrl")
            return cached as RedirectToOriginalResponse
        }

        // otherwise do manual DB operations
        println("❌ Cache MISS for: $shortUrl - querying database")

        val response = RedirectToOriginalResponse(mapping.originalUrl)

        // Add new value to cache
        redisTemplate.opsForValue().set(cacheKey, response, Duration.ofHours(1))
        println("💾 Stored in cache: $cacheKey")

        return response
    }

    fun getAnalytics(shortUrl: String): UrlMapping {
        return repository.findByShortUrl(shortUrl)
            .orElseThrow { IllegalArgumentException("Short URL not found") }
    }

    private fun generateShortCode(): String {
        // Your business logic here
        val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..6)
            .map { chars.random() }
            .joinToString("")
    }
}

