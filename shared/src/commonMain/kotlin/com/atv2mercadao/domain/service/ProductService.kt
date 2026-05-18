package com.atv2mercadao.domain.service

import com.atv2mercadao.domain.exception.BadRequestException
import com.atv2mercadao.domain.exception.NotFoundException
import com.atv2mercadao.domain.models.CreateProductRequest
import com.atv2mercadao.domain.models.Product
import com.atv2mercadao.domain.models.UpdateProductRequest
import com.atv2mercadao.domain.repository.ProductRepository

class ProductService(
    private val repository: ProductRepository,
) {
    suspend fun list(): List<Product> = repository.findAll()

    suspend fun getById(id: String): Product {
        validateUuid(id, "ID do produto")
        return repository.findById(id) ?: throw NotFoundException("Produto nÃ£o encontrado: $id")
    }

    suspend fun create(request: CreateProductRequest): Product {
        validateCreate(request)
        return repository.create(request)
    }

    suspend fun update(id: String, request: UpdateProductRequest): Product {
        validateUuid(id, "ID do produto")
        if (request.name == null && request.description == null &&
            request.sku == null && request.category == null
        ) {
            throw BadRequestException("Informe ao menos um campo para atualizar")
        }
        request.name?.let { requireNotBlank(it, "name") }
        request.sku?.let { requireNotBlank(it, "sku") }
        return repository.update(id, request)
            ?: throw NotFoundException("Produto nÃ£o encontrado: $id")
    }

    suspend fun delete(id: String) {
        validateUuid(id, "ID do produto")
        if (!repository.delete(id)) {
            throw NotFoundException("Produto nÃ£o encontrado: $id")
        }
    }

    private fun validateCreate(request: CreateProductRequest) {
        requireNotBlank(request.name, "name")
        requireNotBlank(request.sku, "sku")
    }

    private fun requireNotBlank(value: String, field: String) {
        if (value.isBlank()) {
            throw BadRequestException("Campo '$field' Ã© obrigatÃ³rio")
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
