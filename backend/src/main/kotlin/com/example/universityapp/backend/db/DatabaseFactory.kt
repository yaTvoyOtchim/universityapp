package com.example.universityapp.backend.db

import com.example.universityapp.backend.config.DatabaseConfig
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import java.sql.Connection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseFactory {

    @Volatile
    private var dataSource: HikariDataSource? = null

    @Synchronized
    fun init(config: DatabaseConfig) {
        if (dataSource != null) return

        val hikariConfig = HikariConfig().apply {
            jdbcUrl = config.url
            username = config.user
            password = config.password
            driverClassName = "org.postgresql.Driver"
            maximumPoolSize = 10
            minimumIdle = 1
            isAutoCommit = true
            validate()
        }

        dataSource = HikariDataSource(hikariConfig).also { source ->
            SchemaInitializer.initialize(source)
        }
    }

    suspend fun <T> dbQuery(block: (Connection) -> T): T {
        val source = requireNotNull(dataSource) {
            "DatabaseFactory has not been initialized."
        }

        return withContext(Dispatchers.IO) {
            source.connection.use(block)
        }
    }
}
