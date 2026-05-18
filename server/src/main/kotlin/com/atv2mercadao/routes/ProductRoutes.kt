package com.atv2mercadao.routes

import com.atv2mercadao.domain.models.CreateProductRequest
import com.atv2mercadao.domain.models.UpdateProductRequest
import com.atv2mercadao.domain.service.ProductService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.productRoutes(productService: ProductService) {
    route("/products") {
        get {
            call.respond(productService.list())
        }

        get("/{id}") {
            val id = call.parameters["id"]!!
            call.respond(productService.getById(id))
        }

        post {
            val body = call.receive<CreateProductRequest>()
            val created = productService.create(body)
            call.respond(HttpStatusCode.Created, created)
        }

        put("/{id}") {
            val id = call.parameters["id"]!!
            val body = call.receive<UpdateProductRequest>()
            call.respond(productService.update(id, body))
        }

        delete("/{id}") {
            val id = call.parameters["id"]!!
            productService.delete(id)
            call.respond(HttpStatusCode.NoContent)
        }
    }
}
