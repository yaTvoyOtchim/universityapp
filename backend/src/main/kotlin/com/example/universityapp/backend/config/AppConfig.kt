package com.example.universityapp.backend.config

data class DatabaseConfig(
    val url: String,
    val user: String,
    val password: String
)

data class JwtConfig(
    val secret: String,
    val issuer: String,
    val audience: String,
    val realm: String,
    val expiresInHours: Long
)

data class AppConfig(
    val port: Int,
    val database: DatabaseConfig,
    val jwt: JwtConfig
) {
    companion object {
        fun fromEnvironment(): AppConfig {
            val port = System.getenv("APP_PORT")?.toIntOrNull() ?: 8080
            val dbHost = System.getenv("DB_HOST") ?: "localhost"
            val dbPort = System.getenv("DB_PORT") ?: "55432"
            val dbName = System.getenv("DB_NAME") ?: "universityapp"
            val dbUser = System.getenv("DB_USER") ?: "universityapp"
            val dbPassword = System.getenv("DB_PASSWORD") ?: "universityapp"
            val jwtSecret = System.getenv("JWT_SECRET") ?: "dev-universityapp-secret-change-me"
            val jwtIssuer = System.getenv("JWT_ISSUER") ?: "universityapp-backend"
            val jwtAudience = System.getenv("JWT_AUDIENCE") ?: "universityapp-mobile"
            val jwtRealm = System.getenv("JWT_REALM") ?: "universityapp-api"
            val jwtExpiresInHours = System.getenv("JWT_EXPIRES_IN_HOURS")?.toLongOrNull() ?: 24L

            return AppConfig(
                port = port,
                database = DatabaseConfig(
                    url = "jdbc:postgresql://$dbHost:$dbPort/$dbName",
                    user = dbUser,
                    password = dbPassword
                ),
                jwt = JwtConfig(
                    secret = jwtSecret,
                    issuer = jwtIssuer,
                    audience = jwtAudience,
                    realm = jwtRealm,
                    expiresInHours = jwtExpiresInHours
                )
            )
        }
    }
}
