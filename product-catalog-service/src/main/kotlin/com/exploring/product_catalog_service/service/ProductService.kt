package com.exploring.product_catalog_service.service

import com.exploring.product_catalog_service.dto.CreateProductRequest
import com.exploring.product_catalog_service.dto.UpdateProductRequest
import com.exploring.product_catalog_service.entity.Product
import com.exploring.product_catalog_service.repository.ProductRepository
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.Instant

@Service
class ProductService(
    private val repository: ProductRepository,
    private val redisTemplate: RedisTemplate<String, Any>
) {
    companion object {
        // Matches the 5-minute TTL example used to reason about cache staleness
        private val PRODUCT_CACHE_TTL: Duration = Duration.ofMinutes(5)
        private const val FEATURED_CACHE_KEY = "products:featured"
    }

    private fun cacheKey(productId: Long) = "product:$productId"

    fun createProduct(request: CreateProductRequest): Product {
        val product = Product(
            name = request.name,
            description = request.description,
            price = request.price,
            category = request.category,
            trending = request.trending
        )
        return repository.save(product)
    }

    // Cache-aside read for a single product
    fun getProduct(productId: Long): Product {
        val key = cacheKey(productId)
        val cached = redisTemplate.opsForValue().get(key)

        if (cached != null) {
            println("✅ Cache HIT for product: $productId")
            return cached as Product
        }

        println("❌ Cache MISS for product: $productId - querying database")
        val product = repository.findById(productId)
            .orElseThrow { IllegalArgumentException("Product not found: $productId") }

        redisTemplate.opsForValue().set(key, product, PRODUCT_CACHE_TTL)
        return product
    }

    // Search is not cached: the query space is effectively unbounded,
    // unlike single-product lookups or the featured list
    fun searchProducts(query: String): List<Product> {
        return repository.findByNameContainingIgnoreCase(query)
    }

    // Featured/trending products are a good caching candidate: small, high-read, low-churn
    fun getFeaturedProducts(): List<Product> {
        val cached = redisTemplate.opsForValue().get(FEATURED_CACHE_KEY)

        if (cached != null) {
            println("✅ Cache HIT for featured products")
            @Suppress("UNCHECKED_CAST")
            return cached as List<Product>
        }

        println("❌ Cache MISS for featured products - querying database")
        val featured = repository.findByTrendingTrue()
        redisTemplate.opsForValue().set(FEATURED_CACHE_KEY, featured, PRODUCT_CACHE_TTL)
        return featured
    }

    fun updateProduct(productId: Long, request: UpdateProductRequest): Product {
        val product = repository.findById(productId)
            .orElseThrow { IllegalArgumentException("Product not found: $productId") }

        request.name?.let { product.name = it }
        request.description?.let { product.description = it }
        request.price?.let { product.price = it }
        request.category?.let { product.category = it }
        request.trending?.let { product.trending = it }
        product.updatedAt = Instant.now()

        val saved = repository.save(product)

        // Invalidate affected cache entries on write (cache-aside)
        redisTemplate.delete(cacheKey(productId))
        redisTemplate.delete(FEATURED_CACHE_KEY)

        return saved
    }
}
