package com.atv2mercadao.domain.repository

import com.atv2mercadao.domain.models.CreateProductRequest
import com.atv2mercadao.domain.models.Product
import com.atv2mercadao.domain.models.UpdateProductRequest

interface ProductRepository {
    suspend fun findAll(): List<Product>
    suspend fun findById(id: String): Product?
    suspend fun create(request: CreateProductRequest): Product
    suspend fun update(id: String, request: UpdateProductRequest): Product?
    suspend fun delete(id: String): Boolean
    suspend fun exists(id: String): Boolean
}
