package com.exploring.spring_boot_crash_course.service

import com.exploring.spring_boot_crash_course.repository.UrlMappingRepository
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service

@Service
class AsyncAnalyticsService(
    private val repository: UrlMappingRepository
) {
    @Async  // ← Spring handles threading
    fun incrementCounter(shortUrl: String) {
        val mapping = repository.findByShortUrl(shortUrl)
            .orElseThrow { IllegalArgumentException("Short URL not found") }
        mapping.redirectCount += 1
        repository.save(mapping)
    }
}
