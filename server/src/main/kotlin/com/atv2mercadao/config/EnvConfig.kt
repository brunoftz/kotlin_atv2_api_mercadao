package com.atv2mercadao.config

import java.io.File
import java.util.Properties

object EnvConfig {

    fun loadSupabaseCredentials(): Pair<String, String>? {
        val merged = Properties()

        loadFromFiles(merged)

        var url = System.getProperty("SUPABASE_URL")
            ?: System.getenv("SUPABASE_URL")
            ?: merged.getProperty("SUPABASE_URL")
        var key = System.getProperty("SUPABASE_KEY")
            ?: System.getenv("SUPABASE_KEY")
            ?: merged.getProperty("SUPABASE_KEY")

        if (url == null || key == null) return null

        url = normalizeSupabaseUrl(url)
        return url to key.trim()
    }

    private fun loadFromFiles(target: Properties) {
        val candidates = listOf(
            "local.properties",
            "../local.properties",
            ".env",
            "../.env",
            "../../.env",
        )
        candidates
            .map { File(it) }
            .filter { it.exists() }
            .forEach { file ->
                when (file.name) {
                    ".env" -> loadDotEnv(file, target)
                    else -> file.inputStream().use { target.load(it) }
                }
            }
    }

    private fun loadDotEnv(file: File, target: Properties) {
        file.readLines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) return@forEach
            val separator = trimmed.indexOf('=')
            if (separator <= 0) return@forEach
            val key = trimmed.substring(0, separator).trim()
            var value = trimmed.substring(separator + 1).trim()
            if (
                (value.startsWith("\"") && value.endsWith("\"")) ||
                (value.startsWith("'") && value.endsWith("'"))
            ) {
                value = value.substring(1, value.length - 1)
            }
            target.setProperty(key, value)
        }
    }

    fun normalizeSupabaseUrl(url: String): String =
        url.trim()
            .trimEnd('/')
            .removeSuffix("/rest/v1")
            .trimEnd('/')
}
