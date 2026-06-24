package com.example.universityapp.backend

import com.example.universityapp.backend.auth.JwtService
import com.example.universityapp.backend.api.ApiException
import com.example.universityapp.backend.api.ErrorResponse
import com.example.universityapp.backend.api.registerApiRoutes
import com.example.universityapp.backend.config.AppConfig
import com.example.universityapp.backend.db.DatabaseFactory
import com.example.universityapp.backend.repository.UniversityRepository
import io.ktor.serialization.jackson.jackson
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.callloging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.routing.routing
import org.slf4j.event.Level

fun main() {
    val config = AppConfig.fromEnvironment()
    embeddedServer(
        factory = Netty,
        host = "0.0.0.0",
        port = config.port
    ) {
        module(config)
    }.start(wait = true)
}

fun Application.module(config: AppConfig = AppConfig.fromEnvironment()) {
    DatabaseFactory.init(config.database)
    val jwtService = JwtService(config.jwt)

    install(CallLogging) {
        level = Level.INFO
    }
    install(ContentNegotiation) {
        jackson()
    }
    install(Authentication) {
        jwt("auth-jwt") {
            realm = config.jwt.realm
            verifier(jwtService.verifier)
            validate { credential ->
                val userId = credential.payload.getClaim("userId").asInt()
                if (userId != null) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
            challenge { _, _ ->
                call.respond(
                    io.ktor.http.HttpStatusCode.Unauthorized,
                    ErrorResponse("Token is not valid or has expired.")
                )
            }
        }
    }
    install(StatusPages) {
        exception<ApiException> { call, exception ->
            call.respond(exception.statusCode, ErrorResponse(exception.message))
        }
        exception<Throwable> { call, exception ->
            this@module.environment.log.error("Unhandled backend error", exception)
            call.respond(
                io.ktor.http.HttpStatusCode.InternalServerError,
                ErrorResponse("Internal server error.")
            )
        }
    }

    val repository = UniversityRepository()
    routing {
        registerApiRoutes(repository, jwtService)
    }
}
