package com.exploring.spring_boot_crash_course

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching
import org.springframework.scheduling.annotation.EnableAsync

@SpringBootApplication
@EnableCaching
@EnableAsync
class SpringBootCrashCourseApplication

fun main(args: Array<String>) {
	runApplication<SpringBootCrashCourseApplication>(*args)
}
