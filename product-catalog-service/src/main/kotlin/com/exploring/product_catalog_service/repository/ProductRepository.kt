package com.exploring.product_catalog_service.repository

import com.exploring.product_catalog_service.entity.Product
import org.springframework.data.jpa.repository.JpaRepository

interface ProductRepository : JpaRepository<Product, Long> {
    fun findByNameContainingIgnoreCase(name: String): List<Product>
    fun findByTrendingTrue(): List<Product>
}
