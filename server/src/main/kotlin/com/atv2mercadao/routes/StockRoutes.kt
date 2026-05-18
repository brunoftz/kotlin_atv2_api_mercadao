package com.atv2mercadao.routes

import com.atv2mercadao.domain.models.CreateStockItemRequest
import com.atv2mercadao.domain.models.UpdateStockItemRequest
import com.atv2mercadao.domain.service.StockService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.stockRoutes(stockService: StockService) {
    route("/stock") {
        get("/summary") {
            call.respond(stockService.getSummary())
        }

        get {
            call.respond(stockService.list())
        }

        get("/{id}") {
            val id = call.parameters["id"]!!
            call.respond(stockService.getById(id))
        }

        post {
            val body = call.receive<CreateStockItemRequest>()
            val created = stockService.create(body)
            call.respond(HttpStatusCode.Created, created)
        }

        put("/{id}") {
            val id = call.parameters["id"]!!
            val body = call.receive<UpdateStockItemRequest>()
            call.respond(stockService.update(id, body))
        }

        delete("/{id}") {
            val id = call.parameters["id"]!!
            stockService.delete(id)
            call.respond(HttpStatusCode.NoContent)
        }
    }
}
