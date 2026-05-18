package com.atv2mercadao.data

import com.atv2mercadao.domain.exception.ConflictException
import com.atv2mercadao.domain.models.CreateProductRequest
import com.atv2mercadao.domain.models.Product
import com.atv2mercadao.domain.models.ProductInsert
import com.atv2mercadao.domain.models.ProductUpdate
import com.atv2mercadao.domain.models.UpdateProductRequest
import com.atv2mercadao.domain.repository.ProductRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class SupabaseProductRepository(
    private val supabase: SupabaseClient,
) : ProductRepository {

    override suspend fun findAll(): List<Product> =
        supabase.from(TABLE).select {
            order(column = "created_at", order = Order.DESCENDING)
        }.decodeList()

    override suspend fun findById(id: String): Product? =
        supabase.from(TABLE).select {
            filter { eq("id", id) }
        }.decodeList<Product>().firstOrNull()

    override suspend fun create(request: CreateProductRequest): Product {
        val payload = ProductInsert(
            name = request.name.trim(),
            description = request.description?.trim(),
            sku = request.sku.trim(),
            category = request.category?.trim(),
        )
        return try {
            supabase.from(TABLE).insert(payload) {
                select()
            }.decodeSingle()
        } catch (e: Exception) {
            if (isUniqueViolation(e)) {
                throw ConflictException("SKU jÃ¡ cadastrado: ${request.sku}")
            }
            throw e
        }
    }

    override suspend fun update(id: String, request: UpdateProductRequest): Product? {
        val payload = ProductUpdate(
            name = request.name?.trim(),
            description = request.description?.trim(),
            sku = request.sku?.trim(),
            category = request.category?.trim(),
        )
        if (payload.name == null && payload.description == null &&
            payload.sku == null && payload.category == null
        ) {
            return findById(id)
        }
        return try {
            supabase.from(TABLE).update(payload) {
                filter { eq("id", id) }
                select()
            }.decodeList<Product>().firstOrNull()
        } catch (e: Exception) {
            if (isUniqueViolation(e)) {
                throw ConflictException("SKU jÃ¡ cadastrado: ${request.sku}")
            }
            throw e
        }
    }

    override suspend fun delete(id: String): Boolean {
        if (findById(id) == null) return false
        supabase.from(TABLE).delete {
            filter { eq("id", id) }
        }
        return true
    }

    override suspend fun exists(id: String): Boolean = findById(id) != null

    private fun isUniqueViolation(e: Exception): Boolean {
        val msg = e.message?.lowercase() ?: return false
        return msg.contains("duplicate") || msg.contains("unique") || msg.contains("23505")
    }

    companion object {
        private const val TABLE = "products"
    }
}
