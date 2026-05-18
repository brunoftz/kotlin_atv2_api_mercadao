package com.atv2mercadao.domain.service

import com.atv2mercadao.domain.exception.BadRequestException
import com.atv2mercadao.domain.exception.NotFoundException
import com.atv2mercadao.domain.models.CreateStockItemRequest
import com.atv2mercadao.domain.models.StockItem
import com.atv2mercadao.domain.models.StockSummary
import com.atv2mercadao.domain.models.UpdateStockItemRequest
import com.atv2mercadao.domain.repository.ProductRepository
import com.atv2mercadao.domain.repository.StockRepository

class StockService(
    private val stockRepository: StockRepository,
    private val productRepository: ProductRepository,
) {
    suspend fun list(): List<StockItem> = stockRepository.findAll()

    suspend fun getSummary(): List<StockSummary> = stockRepository.getSummary()

    suspend fun getById(id: String): StockItem {
        validateUuid(id, "ID do item de estoque")
        return stockRepository.findById(id)
            ?: throw NotFoundException("Item de estoque nÃ£o encontrado: $id")
    }

    suspend fun create(request: CreateStockItemRequest): StockItem {
        validateCreate(request)
        if (!productRepository.exists(request.productId)) {
            throw BadRequestException("Produto nÃ£o encontrado: ${request.productId}")
        }
        return stockRepository.create(request)
    }

    suspend fun update(id: String, request: UpdateStockItemRequest): StockItem {
        validateUuid(id, "ID do item de estoque")
        if (request.productId == null && request.quantity == null &&
            request.unitPrice == null && request.location == null
        ) {
            throw BadRequestException("Informe ao menos um campo para atualizar")
        }
        request.productId?.let {
            validateUuid(it, "product_id")
            if (!productRepository.exists(it)) {
                throw BadRequestException("Produto nÃ£o encontrado: $it")
            }
        }
        request.quantity?.let { requireNonNegative(it, "quantity") }
        request.unitPrice?.let { requireNonNegative(it, "unit_price") }
        return stockRepository.update(id, request)
            ?: throw NotFoundException("Item de estoque nÃ£o encontrado: $id")
    }

    suspend fun delete(id: String) {
        validateUuid(id, "ID do item de estoque")
        if (!stockRepository.delete(id)) {
            throw NotFoundException("Item de estoque nÃ£o encontrado: $id")
        }
    }

    private fun validateCreate(request: CreateStockItemRequest) {
        validateUuid(request.productId, "product_id")
        requireNonNegative(request.quantity, "quantity")
        requireNonNegative(request.unitPrice, "unit_price")
    }

    private fun requireNonNegative(value: Int, field: String) {
        if (value < 0) {
            throw BadRequestException("Campo '$field' deve ser maior ou igual a zero")
        }
    }

    private fun requireNonNegative(value: Double, field: String) {
        if (value < 0) {
            throw BadRequestException("Campo '$field' deve ser maior ou igual a zero")
        }
    }

    private fun validateUuid(value: String, label: String) {
        if (!UUID_REGEX.matches(value)) {
            throw BadRequestException("$label invÃ¡lido: $value")
        }
    }

    companion object {
        private val UUID_REGEX =
            Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")
    }
}
