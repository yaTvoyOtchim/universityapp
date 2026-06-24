package com.example.universityapp.backend.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import com.example.universityapp.backend.api.UserDto
import com.example.universityapp.backend.config.JwtConfig
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Date

class JwtService(
    private val config: JwtConfig
) {

    private val algorithm = Algorithm.HMAC256(config.secret)

    val verifier: JWTVerifier = JWT
        .require(algorithm)
        .withIssuer(config.issuer)
        .withAudience(config.audience)
        .build()

    fun generateAccessToken(user: UserDto): String {
        return JWT.create()
            .withIssuer(config.issuer)
            .withAudience(config.audience)
            .withClaim("userId", user.id)
            .withClaim("role", user.baseRole)
            .withExpiresAt(Date.from(Instant.now().plus(config.expiresInHours, ChronoUnit.HOURS)))
            .sign(algorithm)
    }
}
