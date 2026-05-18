package com.atv2mercadao.domain.exception

open class ApiException(
    val statusCode: Int,
    override val message: String,
) : Exception(message)

class NotFoundException(message: String = "Recurso nÃ£o encontrado") :
    ApiException(404, message)

class BadRequestException(message: String) :
    ApiException(400, message)

class ConflictException(message: String) :
    ApiException(409, message)
