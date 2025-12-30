package com.exploring.spring_boot_crash_course.entity

import jakarta.persistence.*

@Entity  // Tells JPA: "This is a database table"
@Table(name = "url_mappings")  // Optional: custom table name
data class UrlMapping (
    @Id  // Marks this as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment ID
    val id: Long? = null,

    @Column(nullable = false, unique = true, length = 10)
    val shortUrl: String = "",  // Add default value

    @Column(nullable = false, length = 2048)
    val originalUrl: String = "",  // Add default value

    @Column(nullable = false, updatable = true)
    var redirectCount: Long = 0 // Add default value
)