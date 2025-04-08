

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import util.DatabaseUtil
import java.sql.Connection


class DatabaseUtilTest {

    @Test
    fun testGetConnection() {
        println("\n\n=== DATABASE TESTS ===\n")

        DatabaseUtil.getConnection().use { conn ->
            val stmt = conn.createStatement()
            val rs = stmt.executeQuery("SELECT actor_id, first_name, last_name FROM actor LIMIT 5")

            var rowCount = 0
            while (rs.next()) {
                val id = rs.getInt("actor_id")
                val firstName = rs.getString("first_name")
                val lastName = rs.getString("last_name")
                println("Actor [$id]: $firstName $lastName")
                rowCount++
            }

            // Zdaj preveri, ali smo sploh dobili vsaj eno vrstico
            assertTrue(rowCount > 0, "Pričakovali smo vsaj eno vrsto iz tabele 'actor'")
        }
    }
}