package com.atv2mercadao.data

import com.atv2mercadao.domain.models.CreateStockItemRequest
import com.atv2mercadao.domain.models.StockItem
import com.atv2mercadao.domain.models.StockItemInsert
import com.atv2mercadao.domain.models.StockItemUpdate
import com.atv2mercadao.domain.models.StockSummary
import com.atv2mercadao.domain.models.UpdateStockItemRequest
import com.atv2mercadao.domain.repository.StockRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class SupabaseStockRepository(
    private val supabase: SupabaseClient,
) : StockRepository {

    override suspend fun findAll(): List<StockItem> =
        supabase.from(STOCK_TABLE).select {
            order(column = "updated_at", order = Order.DESCENDING)
        }.decodeList()

    override suspend fun findById(id: String): StockItem? =
        supabase.from(STOCK_TABLE).select {
            filter { eq("id", id) }
        }.decodeList<StockItem>().firstOrNull()

    override suspend fun create(request: CreateStockItemRequest): StockItem {
        val payload = StockItemInsert(
            productId = request.productId,
            quantity = request.quantity,
            unitPrice = request.unitPrice,
            location = request.location?.trim(),
        )
        return supabase.from(STOCK_TABLE).insert(payload) {
            select()
        }.decodeSingle()
    }

    override suspend fun update(id: String, request: UpdateStockItemRequest): StockItem? {
        val payload = StockItemUpdate(
            productId = request.productId,
            quantity = request.quantity,
            unitPrice = request.unitPrice,
            location = request.location?.trim(),
        )
        if (payload.productId == null && payload.quantity == null &&
            payload.unitPrice == null && payload.location == null
        ) {
            return findById(id)
        }
        return supabase.from(STOCK_TABLE).update(payload) {
            filter { eq("id", id) }
            select()
        }.decodeList<StockItem>().firstOrNull()
    }

    override suspend fun delete(id: String): Boolean {
        if (findById(id) == null) return false
        supabase.from(STOCK_TABLE).delete {
            filter { eq("id", id) }
        }
        return true
    }

    override suspend fun getSummary(): List<StockSummary> =
        supabase.from(SUMMARY_VIEW).select {
            order(column = "product_name", order = Order.ASCENDING)
        }.decodeList()

    companion object {
        private const val STOCK_TABLE = "stock_items"
        private const val SUMMARY_VIEW = "stock_summary"
    }
}
