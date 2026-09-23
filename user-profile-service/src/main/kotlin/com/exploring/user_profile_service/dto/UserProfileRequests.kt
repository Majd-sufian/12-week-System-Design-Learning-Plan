package com.exploring.user_profile_service.dto

data class CreateUserProfileRequest(
    val name: String,
    val address: String? = null,
    val metadata: String? = null
)

data class UpdateUserProfileRequest(
    val name: String? = null,
    val address: String? = null,
    val metadata: String? = null
)
