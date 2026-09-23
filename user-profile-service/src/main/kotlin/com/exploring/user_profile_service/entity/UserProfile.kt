package com.exploring.user_profile_service.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "user_profiles")
data class UserProfile(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val userId: Long? = null,

    @Column(nullable = false, length = 255)
    var name: String = "",

    @Column(nullable = true, length = 512)
    var address: String? = null,

    // Free-form profile metadata (stored as JSON text)
    @Column(nullable = true, columnDefinition = "TEXT")
    var metadata: String? = null,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(nullable = false)
    var updatedAt: Instant = Instant.now()
)
