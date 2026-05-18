import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinSerialization)
    application
}

group = "com.atv2mercadao"
version = "1.0.0"

kotlin {
    jvmToolchain(21)
}

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(FileInputStream(localPropertiesFile))
}
val dotEnvFile = rootProject.file(".env")
if (dotEnvFile.exists()) {
    dotEnvFile.readLines().forEach { line ->
        val trimmed = line.trim()
        if (trimmed.isEmpty() || trimmed.startsWith("#")) return@forEach
        val separator = trimmed.indexOf('=')
        if (separator <= 0) return@forEach
        val key = trimmed.substring(0, separator).trim()
        val value = trimmed.substring(separator + 1).trim()
        localProperties.setProperty(key, value)
    }
}

application {
    mainClass.set("com.atv2mercadao.ApplicationKt")
    
    val supabaseUrl = localProperties.getProperty("SUPABASE_URL")
    val supabaseKey = localProperties.getProperty("SUPABASE_KEY")
    
    val jvmArgs = mutableListOf<String>()
    jvmArgs.add("-Dio.ktor.development=true")
    
    if (supabaseUrl != null && supabaseKey != null) {
        jvmArgs.add("-DSUPABASE_URL=$supabaseUrl")
        jvmArgs.add("-DSUPABASE_KEY=$supabaseKey")
    }
    
    applicationDefaultJvmArgs = jvmArgs
}

dependencies {
    implementation(projects.shared)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.logback)
}