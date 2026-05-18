package com.atv2mercadao

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform