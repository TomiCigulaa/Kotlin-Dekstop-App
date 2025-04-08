
package util
import com.beust.klaxon.Klaxon
import java.io.InputStream
import java.sql.Connection
import java.sql.DriverManager

// Data class for confing.json
data class DatabaseConfig(
    val url: String,
    val username: String,
    val password: String
)


object DatabaseUtil {
    // Use lazy to ensure the config is loaded only once when it is first needed
    private val config: DatabaseConfig by lazy { loadConfig() }

    // Connection for database
    fun getConnection(): Connection {
        // Load drivers
        Class.forName("com.mysql.cj.jdbc.Driver")

        return DriverManager.getConnection(
            config.url,
            config.username,
            config.password
        )
    }

    // Load config.json and parse it into database config
    private fun loadConfig(): DatabaseConfig {
        // Read config.json
        val inputStream: InputStream? =
            this::class.java.getResourceAsStream("/config.json")

        requireNotNull(inputStream) {
            "config.json was not found! Verify if /config.json is in resources"
        }

        val klaxon = Klaxon()
        return klaxon.parse<DatabaseConfig>(inputStream)
            ?: throw IllegalStateException("Failed to read config.json. Check the structure of the JSON")
    }
}