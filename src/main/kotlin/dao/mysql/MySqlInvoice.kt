package dao.mysql

import Company
import Invoice
import dao.CompanyDao
import dao.InvoiceDao
import util.DatabaseUtil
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
                stmt.setString(1, issuer.registrationNumber)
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
        DatabaseUtil.getConnection()?.use { conn ->
            conn.prepareStatement(SQL_INSERT_INVOICE).use { stmt ->
                stmt.setBytes(1, uuidToBytes(obj.id))
                stmt.setString(2, obj.issuer.registrationNumber)
                if (obj.customer != null) {
                    stmt.setString(3, obj.customer.registrationNumber)
                } else {
                    stmt.setNull(3, java.sql.Types.VARCHAR)
                }
                stmt.setString(4, obj.cashier)
                stmt.setTimestamp(5, java.sql.Timestamp.valueOf(obj.issuedDate))
                stmt.setTimestamp(6, java.sql.Timestamp.valueOf(obj.created))
                stmt.setTimestamp(7, java.sql.Timestamp.valueOf(obj.modified))
                return stmt.executeUpdate() == 1
            }
        }
        return false
    }

    override fun update(obj: Invoice): Boolean {
        DatabaseUtil.getConnection()?.use { conn ->
            conn.prepareStatement(SQL_UPDATE_INVOICE).use { stmt ->
                stmt.setString(1, obj.issuer.registrationNumber)
                if (obj.customer != null) {
                    stmt.setString(2, obj.customer.registrationNumber)
                } else {
                    stmt.setNull(2, java.sql.Types.VARCHAR)
                }
                stmt.setString(3, obj.cashier)
                stmt.setTimestamp(4, java.sql.Timestamp.valueOf(obj.issuedDate))
                stmt.setTimestamp(5, java.sql.Timestamp.valueOf(obj.modified))
                stmt.setBytes(6, uuidToBytes(obj.id))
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
        val idBytes = rs.getBytes("id") ?: throw SQLException("UUID is null in DB")
        val id = ByteBuffer.wrap(idBytes).let { UUID(it.long, it.long) }
        val issuerReg = rs.getString("registration_number")
        val issuer = companyDao.getByRegistrationNumber(issuerReg)
            ?: throw SQLException("Issuer not found: $issuerReg")
        val custReg = rs.getString("customer_registration_number")
        val customer = if (!custReg.isNullOrEmpty()) {
            companyDao.getByRegistrationNumber(custReg)
        } else {
            null
        }
        val cashier = rs.getString("cashier")
        val issuedDate = rs.getTimestamp("issued_date").toLocalDateTime()
        val created = rs.getTimestamp("created_at").toLocalDateTime()
        val modified = rs.getTimestamp("modified_at").toLocalDateTime()

        return Invoice(
            id = id,
            issuer = issuer,
            customer = customer,
            cashier = cashier,
            issuedDate = issuedDate,
            created = created,
            modified = modified
        )
    }

    companion object {
        private const val TABLE_NAME = "mydb.Invoice"
        private const val SQL_FIND_BY_ISSUER =
            "SELECT * FROM $TABLE_NAME WHERE registration_number = ? LIMIT 1"
        private const val SQL_FIND_BY_CASHIER =
            "SELECT * FROM $TABLE_NAME WHERE cashier = ? LIMIT 1"
        private const val SQL_GET_ALL = "SELECT * FROM $TABLE_NAME"
        private const val SQL_GET_BY_ID = "SELECT * FROM $TABLE_NAME WHERE id = ?"
        private const val SQL_INSERT_INVOICE = """
            INSERT INTO $TABLE_NAME
              (id, registration_number, customer_registration_number, cashier, issued_date, created_at, modified_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """
        private const val SQL_UPDATE_INVOICE = """
            UPDATE $TABLE_NAME SET
              registration_number = ?,
              customer_registration_number = ?,
              cashier = ?,
              issued_date = ?,
              modified_at = ?
            WHERE id = ?
        """
        private const val SQL_DELETE_INVOICE =
            "DELETE FROM $TABLE_NAME WHERE id = ?"
    }
}
