package com.exploring.user_profile_service.service

import com.exploring.user_profile_service.dto.CreateUserProfileRequest
import com.exploring.user_profile_service.dto.UpdateUserProfileRequest
import com.exploring.user_profile_service.entity.UserProfile
import com.exploring.user_profile_service.repository.UserProfileRepository
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.Instant

@Service
class UserProfileService(
    private val repository: UserProfileRepository,
    private val redisTemplate: RedisTemplate<String, Any>
) {
    private fun cacheKey(userId: Long) = "user:$userId"

    fun createProfile(request: CreateUserProfileRequest): UserProfile {
        val profile = UserProfile(
            name = request.name,
            address = request.address,
            metadata = request.metadata
        )
        return repository.save(profile)
    }

    // Cache-aside read: check cache first, fall back to DB on miss, populate cache
    fun getProfile(userId: Long): UserProfile {
        val key = cacheKey(userId)
        val cached = redisTemplate.opsForValue().get(key)

        if (cached != null) {
            println("✅ Cache HIT for user: $userId")
            return cached as UserProfile
        }

        println("❌ Cache MISS for user: $userId - querying database")
        val profile = repository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found: $userId") }

        redisTemplate.opsForValue().set(key, profile, Duration.ofHours(1))
        return profile
    }

    fun updateProfile(userId: Long, request: UpdateUserProfileRequest): UserProfile {
        val profile = repository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found: $userId") }

        request.name?.let { profile.name = it }
        request.address?.let { profile.address = it }
        request.metadata?.let { profile.metadata = it }
        profile.updatedAt = Instant.now()

        val saved = repository.save(profile)

        // Invalidate cache on update so reads don't return stale data
        redisTemplate.delete(cacheKey(userId))

        return saved
    }

    fun deleteProfile(userId: Long) {
        if (!repository.existsById(userId)) {
            throw IllegalArgumentException("User not found: $userId")
        }
        repository.deleteById(userId)

        // Invalidate cache on delete
        redisTemplate.delete(cacheKey(userId))
    }
}
