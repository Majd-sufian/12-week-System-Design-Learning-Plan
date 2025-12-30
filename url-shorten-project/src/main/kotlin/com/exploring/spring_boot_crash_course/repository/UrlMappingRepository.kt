package com.exploring.spring_boot_crash_course.repository

import com.exploring.spring_boot_crash_course.entity.UrlMapping
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface UrlMappingRepository: JpaRepository<UrlMapping, Long> {
    // Spring Data JPA creates the implementation automatically!
    fun findByShortUrl(shortCode: String): Optional<UrlMapping>
}