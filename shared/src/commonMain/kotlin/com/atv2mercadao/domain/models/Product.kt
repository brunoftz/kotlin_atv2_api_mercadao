package com.atv2mercadao.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: String,
    val name: String,
    val description: String? = null,
    val sku: String,
    val category: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
)

@Serializable
data class CreateProductRequest(
    val name: String,
    val description: String? = null,
    val sku: String,
    val category: String? = null,
)

@Serializable
data class UpdateProductRequest(
    val name: String? = null,
    val description: String? = null,
    val sku: String? = null,
    val category: String? = null,
)

@Serializable
data class ProductInsert(
    val name: String,
    val description: String? = null,
    val sku: String,
    val category: String? = null,
)

@Serializable
data class ProductUpdate(
    val name: String? = null,
    val description: String? = null,
    val sku: String? = null,
    val category: String? = null,
)
