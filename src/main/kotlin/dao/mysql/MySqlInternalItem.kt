package dao.mysql

import InternalItem
import dao.InternalItemDao
import dao.mysql.MySqlInternalItem.Companion.TABLE_NAME
import util.DatabaseUtil
import util.UuidUtil.uuidToBytes
import java.nio.ByteBuffer
import java.sql.ResultSet
import java.sql.SQLException
import java.util.*


class MySqlInternalItem : InternalItemDao {
    override fun getByBarcode(barcode: String): InternalItem? {
        val conn = DatabaseUtil.getConnection() ?: return null
        conn.use{
            try {
                val select = it.prepareStatement(SQL_GET_BY_BARCODE)
                select.setString(1, barcode)
                val rs = select.executeQuery()
                if (!rs.next()) return null
                return mapDataToObject(rs)
            }catch (ex: SQLException) {
                println("After query execution: ${ex.message}")
            }
        }
        return null
    }

    override fun getByName(name: String): InternalItem? {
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

    override fun getAll(): List<InternalItem> {
        val conn = DatabaseUtil.getConnection() ?: return emptyList()
        conn.use { connection ->
            try {
                connection
                    .prepareStatement(SQL_GET_ALL)
                    .use { stmt ->
                        stmt.executeQuery().use { rs ->
                            val items = mutableListOf<InternalItem>()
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

    override fun getById(id: UUID): InternalItem? {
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

    override fun insert(obj: InternalItem): Boolean {
        val conn = DatabaseUtil.getConnection() ?: return false
        conn.use{
            val stmt = it.prepareStatement(SQL_INSERT_INTERNAL_ITEM)
            val objID = uuidToBytes(obj.id)
            stmt.setBytes(1, objID)
            stmt.setString(2, obj.name)
            stmt.setBigDecimal(3, obj.price)
            stmt.setBigDecimal(4, obj.discount)
            stmt.setBigDecimal(5, obj.amount)
            stmt.setBigDecimal(6, obj.tax)
            stmt.setString(7, obj.eanCode)
            stmt.setInt(8, obj.department)
            stmt.setInt(9, obj.internalId)
            stmt.setInt(10, obj.weight)
            stmt.setTimestamp(11, java.sql.Timestamp.valueOf(obj.created))
            stmt.setTimestamp(12, java.sql.Timestamp.valueOf(obj.modified))

            return stmt.executeUpdate() == 1
        }
    }

    override fun update(obj: InternalItem): Boolean {
        val conn = DatabaseUtil.getConnection() ?: return false
        conn.use{
            val stmt = it.prepareStatement(SQL_UPDATE_INTERNAL_ITEM)
            val objID = uuidToBytes(obj.id)
            stmt.setBytes(1, objID)
            stmt.setString(2, obj.name)
            stmt.setBigDecimal(3, obj.price)
            stmt.setBigDecimal(4, obj.discount)
            stmt.setBigDecimal(5, obj.amount)
            stmt.setBigDecimal(6, obj.tax)
            stmt.setString(7, obj.eanCode)
            stmt.setInt(8, obj.department)
            stmt.setInt(9, obj.internalId)
            stmt.setInt(10, obj.weight)
            stmt.setTimestamp(11, java.sql.Timestamp.valueOf(obj.created))
            stmt.setTimestamp(12, java.sql.Timestamp.valueOf(obj.modified))

            return stmt.executeUpdate() == 1
        }
    }

    override fun delete(obj: InternalItem): Boolean {
        val conn = DatabaseUtil.getConnection() ?: return false
        conn.use{
            val stmt = it.prepareStatement(SQL_DELETE_INTERNAL_ITEM)
            val objID = uuidToBytes(obj.id)
            stmt.setBytes(1, objID)
            //stmt.setString(1, obj.eanCode)

            println(stmt)
            return stmt.executeUpdate() == 1
        }
    }

    companion object {
        private const val TABLE_NAME = "mydb.Iternal_item"
        private const val SQL_GET_BY_BARCODE = "SELECT * FROM ${TABLE_NAME} WHERE ean_code = ? LIMIT  1"
        private const val SQL_GET_BY_NAME = "SELECT * FROM $TABLE_NAME WHERE name = ? LIMIT  1"
        private const val SQL_GET_BY_ID = "SELECT * FROM $TABLE_NAME WHERE id = ?"
        private const val SQL_GET_ALL = "SELECT * FROM $TABLE_NAME"
        private const val SQL_INSERT_INTERNAL_ITEM = "INSERT INTO $TABLE_NAME (id, name, price, discount, amount, tax, ean_code, department, internal_id, weight, created, modified) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
        private const val SQL_DELETE_INTERNAL_ITEM = "DELETE FROM $TABLE_NAME WHERE id = ?"
        private const val SQL_UPDATE_INTERNAL_ITEM = "UPDATE $TABLE_NAME SET id = ? , name = ?, price = ?, discount = ?, amount = ?, tax = ?, ean_code = ?, department = ?, internal_id = ?, weight = ?, created = ?, modified = ? WHERE id = ?"
    }

    private fun mapDataToObject(rs: ResultSet): InternalItem {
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
        val price = rs.getBigDecimal("price")
        val discount = rs.getBigDecimal("discount")
        val amount = rs.getBigDecimal("amount")
        val tax = rs.getBigDecimal("tax")
        val ean_code = rs.getString("ean_code")
        val department = rs.getInt("department")
        val internal_id = rs.getInt("internal_id")
        val weight = rs.getInt("weight")
        val created = rs.getTimestamp("created").toLocalDateTime()
        val modified = rs.getTimestamp("modified").toLocalDateTime()

        if (id == null) {
            throw NullPointerException("Id cannot be null!")
        }

        return InternalItem(department, internal_id, weight, name, price, discount,tax, amount,created,modified, id)
    }
}