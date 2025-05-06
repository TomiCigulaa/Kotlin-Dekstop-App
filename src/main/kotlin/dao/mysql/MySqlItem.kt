package dao.mysql

import Item
import dao.ItemDao
import java.util.UUID
import java.nio.ByteBuffer
import util.DatabaseUtil
import java.sql.ResultSet
import java.sql.SQLException
import java.util.*
import util.UuidUtil.uuidToBytes

class MySqlItem : ItemDao {
    override fun getByBarcode(barcode: String): Item? {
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

    override fun getByName(name: String): Item? {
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

    override fun getAll(): List<Item> {
        val conn = DatabaseUtil.getConnection() ?: return emptyList()
        conn.use { connection ->
            try {
                connection
                    .prepareStatement(SQL_GET_ALL)
                    .use { stmt ->
                        stmt.executeQuery().use { rs ->
                            val items = mutableListOf<Item>()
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

    override fun getById(id: UUID): Item? {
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

    override fun insert(obj: Item): Boolean {
        val conn = DatabaseUtil.getConnection() ?: return false
        conn.use{
            val stmt = it.prepareStatement(SQL_INSERT_ITEM)
            val objID = uuidToBytes(obj.id)
            stmt.setBytes(1, objID)
            stmt.setString(2, obj.name)
            stmt.setString(3, obj.eanCode)
            stmt.setBigDecimal(4, obj.price)
            stmt.setBigDecimal(5, obj.discount)
            stmt.setBigDecimal(6, obj.tax)
            stmt.setBigDecimal(7, obj.amount)
            stmt.setTimestamp(8, java.sql.Timestamp.valueOf(obj.created))
            stmt.setTimestamp(9, java.sql.Timestamp.valueOf(obj.modified))

            return stmt.executeUpdate() == 1
        }
    }

    override fun update(obj: Item): Boolean {
        val conn = DatabaseUtil.getConnection() ?: return false
        conn.use{
            val stmt = it.prepareStatement(SQL_UPDATE_ITEM)
            val objID = uuidToBytes(obj.id)
            stmt.setBytes(1, objID)
            stmt.setString(2, obj.name)
            stmt.setString(3, obj.eanCode)
            stmt.setBigDecimal(4, obj.price)
            stmt.setBigDecimal(5, obj.discount)
            stmt.setBigDecimal(6, obj.tax)
            stmt.setBigDecimal(7, obj.amount)
            stmt.setTimestamp(8, java.sql.Timestamp.valueOf(obj.created))
            stmt.setTimestamp(9, java.sql.Timestamp.valueOf(obj.modified))

            return stmt.executeUpdate() == 1
        }
    }

    override fun delete(obj: Item): Boolean {
        val conn = DatabaseUtil.getConnection() ?: return false
        conn.use{
            val stmt = it.prepareStatement(SQL_DELETE_ITEM)
            val objID = uuidToBytes(obj.id)
            stmt.setBytes(1, objID)
            //stmt.setString(1, obj.eanCode)

            println(stmt)
            return stmt.executeUpdate() == 1
        }
    }

    companion object {
        private const val TABLE_NAME = "mydb.Item"
        private const val SQL_GET_BY_BARCODE = "SELECT * FROM $TABLE_NAME WHERE ean_code = ? LIMIT  1"
        private const val SQL_GET_BY_NAME = "SELECT * FROM $TABLE_NAME WHERE name = ? LIMIT  1"
        private const val SQL_GET_BY_ID = "SELECT * FROM $TABLE_NAME WHERE id = ?"
        private const val SQL_GET_ALL = "SELECT * FROM $TABLE_NAME"
        private const val SQL_INSERT_ITEM = "INSERT INTO $TABLE_NAME (id, name, ean_code, price, discount, tax, amount, created, modified) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)"
        private const val SQL_DELETE_ITEM = "DELETE FROM $TABLE_NAME WHERE id = ?"
        private const val SQL_UPDATE_ITEM = "UPDATE $TABLE_NAME SET id = ? , name = ?, ean_code = ?, price = ?, discount = ?, tax = ?, amount = ?, created = ?, modified = ? WHERE id = ?"
    }

    private fun mapDataToObject(rs: ResultSet): Item {
        val id: UUID? = try {
            val uuidBytes: ByteArray? = rs.getBytes("id")

            if (uuidBytes != null && uuidBytes.size == 16) {

                val byteBuffer = ByteBuffer.wrap(uuidBytes)
                val high = byteBuffer.getLong()
                val low = byteBuffer.getLong()
                UUID(high, low)
            } else if (uuidBytes != null) {
                println("Opozorilo: Napačna dolžina bajtov (${uuidBytes.size}) za UUID v stolpcu 'id'. Pričakovano 16.")
                null
            } else {
                null
            }
        } catch (e: SQLException) {
            println("SQL Napaka pri branju binarnega UUID iz stolpca 'id': ${e.message}")
            null
        } catch (e: Exception) {
            println("Splošna napaka pri branju/pretvorbi UUID iz stolpca 'id': ${e.message}")
            null
        }

        val name = rs.getString("name")
        val eancode = rs.getString("ean_code")
        val price = rs.getBigDecimal("price")
        val discount = rs.getBigDecimal("discount")
        val tax = rs.getBigDecimal("tax")
        val amount = rs.getBigDecimal("amount")
        val created = rs.getTimestamp("created").toLocalDateTime()
        val modified = rs.getTimestamp("modified").toLocalDateTime()

        if (id == null) {
            throw NullPointerException("Id cannot be null!")
        }

        return Item(name, eancode, price, discount, tax, amount, created, modified, id)
    }
}

