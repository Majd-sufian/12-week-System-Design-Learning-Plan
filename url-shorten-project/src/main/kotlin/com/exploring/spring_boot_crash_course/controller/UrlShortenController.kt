package com.exploring.spring_boot_crash_course.controller

import com.exploring.spring_boot_crash_course.dto.RedirectToOriginalResponse
import com.exploring.spring_boot_crash_course.dto.UrlShortenRequest
import com.exploring.spring_boot_crash_course.dto.UrlShortenResponse
import com.exploring.spring_boot_crash_course.entity.UrlMapping
import com.exploring.spring_boot_crash_course.service.UrlService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/url")  // Base path for all endpoints
class UrlShortenController(
    private val urlService: UrlService
) {
    @GetMapping("/health")
    fun health(): String = "OK"

    @PostMapping("/shorten")
    fun shortenUrl(@RequestBody request: UrlShortenRequest): UrlMapping {
        return urlService.shortenUrl(request)
    }

    @GetMapping("/redirect/{shortUrl}")
    fun redirectToOriginal(@PathVariable shortUrl: String): RedirectToOriginalResponse {
        return urlService.redirectToOriginal(shortUrl)
    }

    @GetMapping("/analytics/{shortUrl}")
    fun getAnalytics(@PathVariable shortUrl: String): UrlMapping {
        return urlService.getAnalytics(shortUrl)
    }
}