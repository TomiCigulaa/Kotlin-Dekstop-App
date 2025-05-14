package dao.mysql

import Company
import dao.CompanyDao
import dao.DaoCrud
import util.DatabaseUtil
import util.UuidUtil.uuidToBytes
import java.nio.ByteBuffer
import java.sql.ResultSet
import java.sql.SQLException
import java.time.LocalDateTime
import java.util.*

class MySqlCompany : CompanyDao {
    override fun getByRegistrationNumber(registrationNumber: String): Company? {
        val conn = DatabaseUtil.getConnection() ?: return null
        conn.use{
            try {
                val select = it.prepareStatement(SQL_GET_BY_REGISTRATION_NUMBER)
                select.setString(1, registrationNumber)
                val rs = select.executeQuery()
                if (!rs.next()) return null
                return mapDataToObject(rs)
            }catch (ex: SQLException) {
                println("After query execution: ${ex.message}")
            }
        }
        return null
    }

    override fun getByName(name: String): Company? {
        val conn = DatabaseUtil.getConnection() ?: return null
        conn.use{
            try {
                val select = it.prepareStatement(SQL_GET_BY_NAME)
                select.setString(1, name)
                val rs = select.executeQuery()
                if (!rs.next()) return null
                return mapDataToObject(rs)
            }catch (ex: SQLException) {
                println(ex.message)
            }
        }
        return null
    }

    override fun getAll(): List<Company> {
        val conn = DatabaseUtil.getConnection() ?: return emptyList()
        conn.use { connection ->
            try {
                connection
                    .prepareStatement(SQL_GET_ALL)
                    .use { stmt ->
                        stmt.executeQuery().use { rs ->
                            val items = mutableListOf<Company>()
                            while (rs.next()) {
                                items.add(mapDataToObject(rs))
                            }
                            return items
                        }
                    }
            } catch (ex: SQLException) {
                println("Database error: ${ex.message}")
            }
        }
        return emptyList()
    }

    override fun getById(id: UUID): Company? {
        val conn = DatabaseUtil.getConnection() ?: return null
        conn.use{
            try {
                val select = it.prepareStatement(SQL_GET_BY_ID)
                val itemId = uuidToBytes(id)
                select.setBytes(1, itemId)
                val rs = select.executeQuery()
                if (!rs.next()) return null
                return mapDataToObject(rs)
            }catch (ex: SQLException) {
                println(ex.message)
            }
        }
        return null
    }

    override fun insert(obj: Company): Boolean {
        val conn = DatabaseUtil.getConnection() ?: return false
        var success = false
        try {
            conn.use { connection -> // Preimenoval sem 'it' v 'connection' za jasnost
                val stmt = connection.prepareStatement(SQL_INSERT_COMPANY)
                val objID = uuidToBytes(obj.id)
                stmt.setBytes(1, objID)
                stmt.setString(2, obj.name)
                stmt.setString(3, obj.taxNumber)
                stmt.setString(4, obj.registrationNumber)
                stmt.setString(5, obj.accountNumber)
                stmt.setString(6, obj.email)
                stmt.setBoolean(7, obj.taxPayer)
                stmt.setTimestamp(8, java.sql.Timestamp.valueOf(obj.created))
                stmt.setTimestamp(9, java.sql.Timestamp.valueOf(obj.modified))

                println("DEBUG MySqlCompany.insert: ID za vstavljanje: ${obj.id}, Bajti: ${objID.contentToString()}")
                val rowsAffected = stmt.executeUpdate()
                println("DEBUG MySqlCompany.insert: Rows affected: $rowsAffected za ID: ${obj.id}")
                success = rowsAffected == 1
            }
        } catch (e: SQLException) {
            println("SQL EXCEPTION v MySqlCompany.insert za ID ${obj.id}: ${e.message}")
            e.printStackTrace()
            return false
        }
        return success
    }

    override fun update(obj: Company): Boolean {
        val conn = DatabaseUtil.getConnection() ?: return false
        conn.use{
            val stmt = it.prepareStatement(SQL_UPDATE_COMPANY)
            val objID = uuidToBytes(obj.id)
            stmt.setBytes(1, objID)
            stmt.setString(2, obj.name)
            stmt.setString(3, obj.taxNumber)
            stmt.setString(4, obj.registrationNumber)
            stmt.setString(5, obj.accountNumber)
            stmt.setString(6, obj.email)
            stmt.setBoolean(7, obj.taxPayer)
            stmt.setTimestamp(8, java.sql.Timestamp.valueOf(obj.created))
            stmt.setTimestamp(9, java.sql.Timestamp.valueOf(obj.modified))

            return stmt.executeUpdate() == 1
        }
    }

    override fun delete(obj: Company): Boolean {
        val conn = DatabaseUtil.getConnection() ?: return false
        conn.use{
            val stmt = it.prepareStatement(SQL_DELETE_COMPANY)
            val objID = uuidToBytes(obj.id)
            stmt.setBytes(1, objID)
            //stmt.setString(1, obj.eanCode)

            println(stmt)
            return stmt.executeUpdate() == 1
        }
    }

    companion object {
        private const val TABLE_NAME = "mydb.Company"
        private const val SQL_GET_BY_REGISTRATION_NUMBER = "SELECT * FROM $TABLE_NAME WHERE registration_number = ? LIMIT  1"
        private const val SQL_GET_BY_NAME = "SELECT * FROM $TABLE_NAME WHERE name = ? LIMIT  1"
        private const val SQL_GET_BY_ID = "SELECT * FROM $TABLE_NAME WHERE id = ?"
        private const val SQL_GET_ALL = "SELECT * FROM $TABLE_NAME"
        private const val SQL_INSERT_COMPANY = "INSERT INTO $TABLE_NAME (id, name, tax_number, registration_number, account_number, email, tax_payer, created, modified) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)"
        private const val SQL_DELETE_COMPANY = "DELETE FROM $TABLE_NAME WHERE id = ?"
        private const val SQL_UPDATE_COMPANY = "UPDATE $TABLE_NAME SET id = ? , name = ?, tax_number = ?, registration_number = ?, account_number = ?, email = ?, tax_payer = ?, created = ?, modified = ? WHERE id = ?"
    }

    private fun mapDataToObject(rs: ResultSet): Company {
        val id: UUID? = try {
            val uuidBytes: ByteArray? = rs.getBytes("id")

            if (uuidBytes != null && uuidBytes.size == 16) {

                val byteBuffer = ByteBuffer.wrap(uuidBytes)
                val high = byteBuffer.getLong()
                val low = byteBuffer.getLong()
                UUID(high, low)
            } else if (uuidBytes != null) {
                println("Warning: Incorrect byte length (${uuidBytes.size}) for UUID in column 'id'. Expected 16.")
                null
            } else {
                null
            }
        } catch (e: SQLException) {
            println("SQL error while reading binary UUID from column 'id': ${e.message}")
            null
        } catch (e: Exception) {
            println("General error while reading/converting UUID from column 'id': ${e.message}")
            null
        }

        val name = rs.getString("name")
        val taxNumber = rs.getString("tax_number")
        val registrationNumber = rs.getString("registration_number")
        val account_number = rs.getString("account_number")
        val email = rs.getString("email")
        val taxpayer = rs.getBoolean("tax_payer")
        val created = rs.getTimestamp("created").toLocalDateTime()
        val modified = rs.getTimestamp("modified").toLocalDateTime()

        if (id == null) {
            throw NullPointerException("Id cannot be null!")
        }

        return Company(name,taxNumber,registrationNumber,account_number,email,taxpayer,created,modified, id)
    }
}