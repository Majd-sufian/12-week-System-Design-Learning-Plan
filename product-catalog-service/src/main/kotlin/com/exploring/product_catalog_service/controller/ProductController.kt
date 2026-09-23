package com.exploring.product_catalog_service.controller

import com.exploring.product_catalog_service.dto.CreateProductRequest
import com.exploring.product_catalog_service.dto.UpdateProductRequest
import com.exploring.product_catalog_service.entity.Product
import com.exploring.product_catalog_service.service.ProductService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/products")
class ProductController(
    private val productService: ProductService
) {
    @GetMapping("/health")
    fun health(): String = "OK"

    @PostMapping
    fun createProduct(@RequestBody request: CreateProductRequest): Product {
        return productService.createProduct(request)
    }

    @GetMapping("/{productId}")
    fun getProduct(@PathVariable productId: Long): Product {
        return productService.getProduct(productId)
    }

    @GetMapping("/search")
    fun searchProducts(@RequestParam q: String): List<Product> {
        return productService.searchProducts(q)
    }

    @GetMapping("/featured")
    fun getFeaturedProducts(): List<Product> {
        return productService.getFeaturedProducts()
    }

    @PutMapping("/{productId}")
    fun updateProduct(@PathVariable productId: Long, @RequestBody request: UpdateProductRequest): Product {
        return productService.updateProduct(productId, request)
    }
}
