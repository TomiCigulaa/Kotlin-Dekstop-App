package dao.mysql

import Company
import InternalItem
import Invoice
import Items
import dao.*
import util.DatabaseUtil
import util.UuidUtil.bytesToUuid
import util.UuidUtil.uuidToBytes
import java.nio.ByteBuffer
import java.sql.Connection
import java.sql.ResultSet
import java.sql.SQLException
import java.util.*

class MySqlInvoice(
    private val companyDao: CompanyDao = MySqlCompany(),
    private val itemDao: ItemDao = MySqlItem(),
    private val internalItemDao: InternalItemDao = MySqlInternalItem(),
    private val invoiceItemDao: InvoiceItemDao = MySqlInvoiceItem(itemDao),
    private val invoiceInternalItemDao: InvoiceInternalItemDao = MySqlInvoiceInternalItemDao(internalItemDao)
) : InvoiceDao {

    override fun findByIssuer(issuer: Company): Invoice? {
        DatabaseUtil.getConnection()?.use { conn ->
            conn.prepareStatement(SQL_FIND_BY_ISSUER).use { stmt ->
                stmt.setBytes(1, uuidToBytes(issuer.id))
                stmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        return mapRowToInvoice(rs, conn)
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
                        return mapRowToInvoice(rs, conn)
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
                        invoices.add(mapRowToInvoice(rs, conn))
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
                        return mapRowToInvoice(rs, conn)
                    }
                }
            }
        }
        return null
    }

    override fun insert(obj: Invoice): Boolean {
        var connection: Connection? = null
        var success = false
        try {
            connection = DatabaseUtil.getConnection() ?: return false
            connection.autoCommit = false // Beggining of transaction

            // 1. Add basic data
            connection.prepareStatement(SQL_INSERT_INVOICE).use { stmt ->
                stmt.setBytes(1, uuidToBytes(obj.id))

                val issuerId = obj.issuer.id
                val issuerIdBytes = uuidToBytes(issuerId)
                stmt.setBytes(2, issuerIdBytes)
                // println("DEBUG MySqlInvoice.insert: Za issuer ID: ${issuerId}, vstavljam bajte: ${issuerIdBytes.contentToString()}")

                if (obj.customer != null) {
                    val customerId = obj.customer!!.id
                    val customerIdBytes = uuidToBytes(customerId)
                    stmt.setBytes(3, customerIdBytes)
                    // println("DEBUG MySqlInvoice.insert: Za customer ID: ${customerId}, vstavljam bajte: ${customerIdBytes.contentToString()}")
                } else {
                    stmt.setNull(3, java.sql.Types.BINARY)
                    // println("DEBUG MySqlInvoice.insert: Za customer vstavljam NULL.")
                }
                stmt.setString(4, obj.cashier)
                stmt.setTimestamp(5, java.sql.Timestamp.valueOf(obj.issuedDate))
                stmt.setTimestamp(6, java.sql.Timestamp.valueOf(obj.created))
                stmt.setTimestamp(7, java.sql.Timestamp.valueOf(obj.modified))

                val rowsAffected = stmt.executeUpdate()
                // println("DEBUG MySqlInvoice.insert: Rows affected for Invoice header: $rowsAffected za Invoice ID: ${obj.id}")
                if (rowsAffected != 1) {
                    throw SQLException("Napaka pri vstavljanju osnovnih podatkov računa ID: ${obj.id}, rows affected: $rowsAffected")
                }
            }

            // 2. Add items data
            obj.items.getItems().forEach { item ->
                // println("DEBUG MySqlInvoice.insert: Vstavljanje postavke ${item.name} (ID: ${item.id}) za Invoice ID ${obj.id}")
                val itemInsertedSuccessfully: Boolean = if (item is InternalItem) {
                    invoiceInternalItemDao.addInvoiceInternalItem(obj.id, item.id, connection)
                } else {
                    invoiceItemDao.addInvoice(obj.id, item.id, connection)
                }

                if (!itemInsertedSuccessfully) {
                    throw SQLException("Napaka pri vstavljanju artikla ${item.name} (ID: ${item.id}) za račun ID: ${obj.id} (podrejena DAO metoda vrnila false)")
                }
                // println("DEBUG MySqlInvoice.insert: Postavka ${item.name} uspešno dodana v transakcijo.")
            }

            connection.commit() // End of transaction
            success = true
            println("INFO MySqlInvoice.insert: Transakcija za Invoice ID ${obj.id} uspešno potrjena (commit).")

        } catch (e: SQLException) {
            println("SQL EXCEPTION v MySqlInvoice.insert za ID ${obj.id}: ${e.message}")
            e.printStackTrace()
            try {
                connection?.rollback() // Rolback for if error
                println("INFO MySqlInvoice.insert: Transakcija za Invoice ID ${obj.id} razveljavljena (rollback).")
            } catch (re: SQLException) {
                println("SQL EXCEPTION med rollback-om: ${re.message}")
                re.printStackTrace()
            }
            success = false
        } finally {
            try {
                connection?.autoCommit = true
                connection?.close() // close connection
            } catch (se: SQLException) {
                println("SQL EXCEPTION pri zapiranju povezave/resetiranju autoCommit: ${se.message}")
                se.printStackTrace()
            }
        }
        return success
    }

    override fun update(obj: Invoice): Boolean {
        var conn: Connection? = null
        var success = false
        try {
            conn = DatabaseUtil.getConnection() ?: return false
            conn.autoCommit = false // Beggining of transaction

            // 1. Update basic data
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

                if (stmt.executeUpdate() != 1) {
                    throw SQLException("Napaka pri posodabljanju osnovnih podatkov računa ID: ${obj.id}")
                }
            }

            // 2. Update items data
            if (!invoiceItemDao.removeAllItemsForInvoice(obj.id, conn)) {
                throw SQLException("Napaka pri brisanju starih Item postavk za račun ID: ${obj.id}")
            }
            if (!invoiceInternalItemDao.removeAllInternalItemsForInvoice(obj.id, conn)) {
                throw SQLException("Napaka pri brisanju starih InternalItem postavk za račun ID: ${obj.id}")
            }

            obj.items.getItems().forEach { item ->
                val itemInserted = if (item is InternalItem) {
                    invoiceInternalItemDao.addInvoiceInternalItem(obj.id, item.id, conn)
                } else {
                    invoiceItemDao.addInvoice(obj.id, item.id, conn)
                }
                if (!itemInserted) {
                    throw SQLException("Napaka pri ponovnem vstavljanju artikla ${item.name} za račun ID: ${obj.id} med posodobitvijo.")
                }
            }

            conn.commit()
            success = true
        } catch (e: SQLException) {
            println("SQL EXCEPTION v MySqlInvoice.update za ID ${obj.id}: ${e.message}")
            e.printStackTrace()
            try { conn?.rollback() } catch (re: SQLException) { println("Rollback exception: ${re.message}") }
            success = false
        } finally {
            try {
                conn?.autoCommit = true
                conn?.close()
            } catch (se: SQLException) { }
        }
        return success
    }

    override fun delete(obj: Invoice): Boolean {
        var conn: Connection? = null
        var success = false
        try {
            conn = DatabaseUtil.getConnection() ?: return false
            conn.autoCommit = false // Beggining of transaction


            // Dele items data
            if (!invoiceItemDao.removeAllItemsForInvoice(obj.id, conn)) {
                throw SQLException("Napaka pri brisanju Item postavk za račun ID: ${obj.id}")
            }
            if (!invoiceInternalItemDao.removeAllInternalItemsForInvoice(obj.id, conn)) {
                throw SQLException("Napaka pri brisanju InternalItem postavk za račun ID: ${obj.id}")
            }

            // Delete basic data
            conn.prepareStatement(SQL_DELETE_INVOICE).use { stmt ->
                stmt.setBytes(1, uuidToBytes(obj.id))
                if (stmt.executeUpdate() != 1) {
                    throw SQLException("Napaka pri brisanju osnovnih podatkov računa ID: ${obj.id}")
                }
            }

            conn.commit()
            success = true
        } catch (e: SQLException) {
            println("SQL EXCEPTION v MySqlInvoice.delete za ID ${obj.id}: ${e.message}")
            e.printStackTrace()
            try { conn?.rollback() } catch (re: SQLException) { println("Rollback exception: ${re.message}") }
            success = false
        } finally {
            try {
                conn?.autoCommit = true
                conn?.close()
            } catch (se: SQLException) { }
        }
        return success
    }

    private fun mapRowToInvoice(rs: ResultSet, conn: Connection): Invoice {
        val id = bytesToUuid(rs.getBytes("id") ?: throw SQLException("ID is null for Invoice"))

        val issuerIdBytes = rs.getBytes("issuer") ?: throw SQLException("Issuer ID is null for Invoice ID: $id")
        val issuerId = bytesToUuid(issuerIdBytes)
        val issuer = companyDao.getById(issuerId)
            ?: throw SQLException("Issuer Company not found for ID: $issuerId (Invoice ID: $id)")

        val customerCompany: Company? = rs.getBytes("customer")?.let { customerBytes ->
            val customerId = bytesToUuid(customerBytes)
            companyDao.getById(customerId)
        }

        val cashier = rs.getString("cashier")
        val issuedDate = rs.getTimestamp("issued_date").toLocalDateTime()
        val created = rs.getTimestamp("created").toLocalDateTime()
        val modified = rs.getTimestamp("modified").toLocalDateTime()

        // Naloži artikle za ta račun
        val invoiceItemsCollection = Items()
        invoiceItemDao.getItemsForInvoice(id, conn).forEach { invoiceItemsCollection.addItem(it) }
        invoiceInternalItemDao.getInternalItemsForInvoice(id, conn).forEach { invoiceItemsCollection.addItem(it) }

        return Invoice(
            id = id,
            issuer = issuer,
            customer = customerCompany,
            cashier = cashier,
            issuedDate = issuedDate,
            created = created,
            modified = modified,
            items = invoiceItemsCollection // Posreduj naložene artikle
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
