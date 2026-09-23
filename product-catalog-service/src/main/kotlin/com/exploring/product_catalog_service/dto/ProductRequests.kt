package com.exploring.product_catalog_service.dto

import java.math.BigDecimal

data class CreateProductRequest(
    val name: String,
    val description: String? = null,
    val price: BigDecimal,
    val category: String? = null,
    val trending: Boolean = false
)

data class UpdateProductRequest(
    val name: String? = null,
    val description: String? = null,
    val price: BigDecimal? = null,
    val category: String? = null,
    val trending: Boolean? = null
)
