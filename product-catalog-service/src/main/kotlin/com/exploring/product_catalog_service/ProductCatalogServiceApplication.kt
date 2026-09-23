package com.exploring.product_catalog_service

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching

@SpringBootApplication
@EnableCaching
class ProductCatalogServiceApplication

fun main(args: Array<String>) {
	runApplication<ProductCatalogServiceApplication>(*args)
}
