package com.atv2mercadao

import com.atv2mercadao.config.EnvConfig
import com.atv2mercadao.data.SupabaseProductRepository
import com.atv2mercadao.data.SupabaseStockRepository
import com.atv2mercadao.domain.service.ProductService
import com.atv2mercadao.domain.service.StockService
import com.atv2mercadao.plugins.configureStatusPages
import com.atv2mercadao.routes.productRoutes
import com.atv2mercadao.routes.stockRoutes
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    val (supabaseUrl, supabaseKey) = EnvConfig.loadSupabaseCredentials()
        ?: error(
            "Configure SUPABASE_URL e SUPABASE_KEY em .env ou local.properties na raiz do projeto",
        )

    val supabase = createAppSupabaseClient(supabaseUrl, supabaseKey)

    val productRepository = SupabaseProductRepository(supabase)
    val stockRepository = SupabaseStockRepository(supabase)
    val productService = ProductService(productRepository)
    val stockService = StockService(stockRepository, productRepository)

    install(ContentNegotiation) {
        json(
            Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
                encodeDefaults = true
            },
        )
    }

    configureStatusPages()

    routing {
        get("/") {
            call.respondText(
                "EstocadÃ£o API â€” endpoints: /products, /stock, /stock/summary",
            )
        }

        productRoutes(productService)
        stockRoutes(stockService)
    }
}
