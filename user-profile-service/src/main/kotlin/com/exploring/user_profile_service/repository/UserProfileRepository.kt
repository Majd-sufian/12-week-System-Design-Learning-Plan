package com.exploring.user_profile_service.repository

import com.exploring.user_profile_service.entity.UserProfile
import org.springframework.data.jpa.repository.JpaRepository

interface UserProfileRepository : JpaRepository<UserProfile, Long>
