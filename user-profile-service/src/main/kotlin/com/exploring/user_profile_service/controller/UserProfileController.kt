package com.exploring.user_profile_service.controller

import com.exploring.user_profile_service.dto.CreateUserProfileRequest
import com.exploring.user_profile_service.dto.UpdateUserProfileRequest
import com.exploring.user_profile_service.entity.UserProfile
import com.exploring.user_profile_service.service.UserProfileService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/users")
class UserProfileController(
    private val userProfileService: UserProfileService
) {
    @GetMapping("/health")
    fun health(): String = "OK"

    @PostMapping
    fun createProfile(@RequestBody request: CreateUserProfileRequest): UserProfile {
        return userProfileService.createProfile(request)
    }

    @GetMapping("/{userId}")
    fun getProfile(@PathVariable userId: Long): UserProfile {
        return userProfileService.getProfile(userId)
    }

    @PutMapping("/{userId}")
    fun updateProfile(@PathVariable userId: Long, @RequestBody request: UpdateUserProfileRequest): UserProfile {
        return userProfileService.updateProfile(userId, request)
    }

    @DeleteMapping("/{userId}")
    fun deleteProfile(@PathVariable userId: Long) {
        userProfileService.deleteProfile(userId)
    }
}
