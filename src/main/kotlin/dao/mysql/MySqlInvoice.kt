package dao.mysql

import Company
import Invoice
import dao.CompanyDao
import dao.InvoiceDao
import util.DatabaseUtil
import util.UuidUtil.bytesToUuid
import util.UuidUtil.uuidToBytes
import java.nio.ByteBuffer
import java.sql.ResultSet
import java.sql.SQLException
import java.util.*

class MySqlInvoice(
    private val companyDao: CompanyDao = MySqlCompany()
) : InvoiceDao {

    override fun findByIssuer(issuer: Company): Invoice? {
        DatabaseUtil.getConnection()?.use { conn ->
            conn.prepareStatement(SQL_FIND_BY_ISSUER).use { stmt ->
                stmt.setBytes(1, uuidToBytes(issuer.id))
                stmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        return mapRowToInvoice(rs)
                    }
                }
            }
        }
        return null
    }

    override fun findByCashier(cashier: String): Invoice? {
        DatabaseUtil.getConnection()?.use { conn ->
            conn.prepareStatement(SQL_FIND_BY_CASHIER).use { stmt ->
                stmt.setString(1, cashier)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        return mapRowToInvoice(rs)
                    }
                }
            }
        }
        return null
    }

    override fun getAll(): List<Invoice> {
        val invoices = mutableListOf<Invoice>()
        DatabaseUtil.getConnection()?.use { conn ->
            conn.prepareStatement(SQL_GET_ALL).use { stmt ->
                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        invoices.add(mapRowToInvoice(rs))
                    }
                }
            }
        }
        return invoices
    }

    override fun getById(id: UUID): Invoice? {
        DatabaseUtil.getConnection()?.use { conn ->
            conn.prepareStatement(SQL_GET_BY_ID).use { stmt ->
                stmt.setBytes(1, uuidToBytes(id))
                stmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        return mapRowToInvoice(rs)
                    }
                }
            }
        }
        return null
    }

    override fun insert(obj: Invoice): Boolean {
        val conn = DatabaseUtil.getConnection() ?: return false
        var success = false
        try {
            conn.use { connection ->
                val stmt = connection.prepareStatement(SQL_INSERT_INVOICE)
                stmt.setBytes(1, uuidToBytes(obj.id))

                val issuerId = obj.issuer.id
                val issuerIdBytes = uuidToBytes(issuerId)
                stmt.setBytes(2, issuerIdBytes)
                println("DEBUG MySqlInvoice.insert: Za issuer ID: ${issuerId}, vstavljam bajte: ${issuerIdBytes.contentToString()}") // <-- DODAJ TO

                if (obj.customer != null) {
                    val customerId = obj.customer!!.id // !! je varno, ker smo preverili != null
                    val customerIdBytes = uuidToBytes(customerId)
                    stmt.setBytes(3, customerIdBytes)
                    println("DEBUG MySqlInvoice.insert: Za customer ID: ${customerId}, vstavljam bajte: ${customerIdBytes.contentToString()}") // <-- DODAJ TO
                } else {
                    stmt.setNull(3, java.sql.Types.BINARY)
                    println("DEBUG MySqlInvoice.insert: Za customer vstavljam NULL.") // <-- DODAJ TO
                }
                stmt.setString(4, obj.cashier)
                stmt.setTimestamp(5, java.sql.Timestamp.valueOf(obj.issuedDate))
                stmt.setTimestamp(6, java.sql.Timestamp.valueOf(obj.created))
                stmt.setTimestamp(7, java.sql.Timestamp.valueOf(obj.modified))

                // Izpis približka SQL poizvedbe (brez dejanskih vrednosti, ker PreparedStatement to ureja interno)
                // println("DEBUG MySqlInvoice.insert: Približek SQL: ${stmt.toString().substringAfter(": ")}")

                val rowsAffected = stmt.executeUpdate()
                println("DEBUG MySqlInvoice.insert: Rows affected: $rowsAffected za Invoice ID: ${obj.id}") // <-- DODAJ TO
                success = rowsAffected == 1
            }
        } catch (e: SQLException) {
            println("SQL EXCEPTION v MySqlInvoice.insert za ID ${obj.id}: ${e.message}")
            e.printStackTrace()
            return false // Eksplicitno vrni false pri izjemi
        }
        return success
    }

    override fun update(obj: Invoice): Boolean {
        DatabaseUtil.getConnection()?.use { conn ->
            conn.prepareStatement(SQL_UPDATE_INVOICE).use { stmt ->
                stmt.setBytes(1, uuidToBytes(obj.issuer.id))
                if (obj.customer != null) {
                    stmt.setBytes(2, uuidToBytes(obj.customer.id))
                } else {
                    stmt.setNull(2, java.sql.Types.BINARY)
                }
                stmt.setString(3, obj.cashier)
                stmt.setTimestamp(4, java.sql.Timestamp.valueOf(obj.issuedDate))
                stmt.setTimestamp(5, java.sql.Timestamp.valueOf(obj.modified))
                stmt.setBytes(6, uuidToBytes(obj.id)) // WHERE clause
                return stmt.executeUpdate() == 1
            }
        }
        return false
    }

    override fun delete(obj: Invoice): Boolean {
        DatabaseUtil.getConnection()?.use { conn ->
            conn.prepareStatement(SQL_DELETE_INVOICE).use { stmt ->
                stmt.setBytes(1, uuidToBytes(obj.id))
                return stmt.executeUpdate() == 1
            }
        }
        return false
    }

    private fun mapRowToInvoice(rs: ResultSet): Invoice {
        val id = bytesToUuid(rs.getBytes("id") ?: throw SQLException("ID is null for Invoice"))

        val issuerIdBytes = rs.getBytes("issuer") ?: throw SQLException("Issuer ID is null for Invoice ID: $id")
        val issuerId = bytesToUuid(issuerIdBytes)
        val issuer = companyDao.getById(issuerId)
            ?: throw SQLException("Issuer Company not found for ID: $issuerId (Invoice ID: $id)")


        val customerCompany: Company?
        val customerBytes = rs.getBytes("customer")

        if (customerBytes != null) {
            val customerId = bytesToUuid(customerBytes)
            customerCompany = companyDao.getById(customerId)
        } else {
            customerCompany = null
        }

        val cashier = rs.getString("cashier")
        val issuedDate = rs.getTimestamp("issued_date").toLocalDateTime()
        val created = rs.getTimestamp("created").toLocalDateTime()
        val modified = rs.getTimestamp("modified").toLocalDateTime()

        return Invoice(
            id = id,
            issuer = issuer,
            customer = customerCompany,
            cashier = cashier,
            issuedDate = issuedDate,
            created = created,
            modified = modified
        )
    }

    companion object {
    private const val TABLE_NAME = "mydb.Invoice"

    private const val SQL_FIND_BY_ISSUER =
        "SELECT * FROM $TABLE_NAME WHERE issuer = ? LIMIT 1"
    private const val SQL_FIND_BY_CASHIER =
        "SELECT * FROM $TABLE_NAME WHERE cashier = ? LIMIT 1"
    private const val SQL_GET_ALL = "SELECT * FROM $TABLE_NAME"
    private const val SQL_GET_BY_ID = "SELECT * FROM $TABLE_NAME WHERE id = ?"

    // Popravljen SQL_INSERT_INVOICE
    private const val SQL_INSERT_INVOICE = """
            INSERT INTO $TABLE_NAME
              (id, issuer, customer, cashier, issued_date, created, modified)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """

    // Popravljen SQL_UPDATE_INVOICE
    private const val SQL_UPDATE_INVOICE = """
            UPDATE $TABLE_NAME SET
              issuer = ?,
              customer = ?,
              cashier = ?,
              issued_date = ?,
              modified = ? 
            WHERE id = ?
        """
    private const val SQL_DELETE_INVOICE =
        "DELETE FROM $TABLE_NAME WHERE id = ?"
    }
}
