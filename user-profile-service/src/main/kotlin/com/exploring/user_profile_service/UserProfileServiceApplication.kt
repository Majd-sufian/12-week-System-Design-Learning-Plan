package com.exploring.user_profile_service

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching

@SpringBootApplication
@EnableCaching
class UserProfileServiceApplication

fun main(args: Array<String>) {
	runApplication<UserProfileServiceApplication>(*args)
}
