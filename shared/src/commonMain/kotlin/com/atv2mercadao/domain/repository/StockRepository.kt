package com.atv2mercadao.domain.repository

import com.atv2mercadao.domain.models.CreateStockItemRequest
import com.atv2mercadao.domain.models.StockItem
import com.atv2mercadao.domain.models.StockSummary
import com.atv2mercadao.domain.models.UpdateStockItemRequest

interface StockRepository {
    suspend fun findAll(): List<StockItem>
    suspend fun findById(id: String): StockItem?
    suspend fun create(request: CreateStockItemRequest): StockItem
    suspend fun update(id: String, request: UpdateStockItemRequest): StockItem?
    suspend fun delete(id: String): Boolean
    suspend fun getSummary(): List<StockSummary>
}
