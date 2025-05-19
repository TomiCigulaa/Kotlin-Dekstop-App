package dao.mysql

import InternalItem
import Item
import dao.InvoiceItemDao
import dao.ItemDao
import util.DatabaseUtil
import util.UuidUtil
import java.sql.Connection
import java.sql.SQLException
import java.util.*

class MySqlInvoiceItem(private val itemDao: ItemDao = MySqlItem()): InvoiceItemDao {
    override fun addInvoice(invoiceId: UUID, itemId: UUID, conn: Connection): Boolean {
        //println("ZAČETEK ADD INVOICE") // debug helper
            try {
                conn.prepareStatement(SQL_ADD_INVOICE_ITEM).use { stmt ->
                    stmt.setBytes(1, UuidUtil.uuidToBytes(itemId))
                    stmt.setBytes(2, UuidUtil.uuidToBytes(invoiceId))
                    return stmt.executeUpdate() == 1
                }
            } catch (e: SQLException) {
                println("SQLException in MySqlInvoiceItemDao.addInvoiceItem: ${e.message}")
                return false
            }

    }

    override fun removeAllItemsForInvoice(invoiceId: UUID, conn: Connection): Boolean {
            conn.prepareStatement(SQL_REMOVE_ALL_INVOICE_ITEM).use { stmt ->
                stmt.setBytes(1, UuidUtil.uuidToBytes(invoiceId))
                stmt.executeUpdate()
                return true
            }
        return false
    }

    override fun getItemsForInvoice(invoiceId: UUID, conn: Connection): List<Item> {
        val items = mutableListOf<Item>()
            conn.prepareStatement(SQL_GET_ALL_INVOICE_ITEMS).use{ stmt ->
                stmt.setBytes(1, UuidUtil.uuidToBytes(invoiceId))
                stmt.executeQuery().use { rs ->
                    while (rs.next()){
                        val itemIdBytes = rs.getBytes("item_id")
                        val itemId = UuidUtil.bytesToUuid(itemIdBytes)
                        itemDao.getById(itemId)?.let { items.add(it) }
                    }
                }
            }
        return items
    }

    companion object {
        private const val TABLE_NAME = "mydb.Invoice_item"
        private const val SQL_ADD_INVOICE_ITEM = "INSERT INTO $TABLE_NAME (item_id, invoice_id) VALUES (?, ?)"
        private const val SQL_REMOVE_ALL_INVOICE_ITEM = "DELETE FROM $TABLE_NAME WHERE invoice_id = ?"
        private const val SQL_GET_ALL_INVOICE_ITEMS = "SELECT * FROM $TABLE_NAME WHERE invoice_id = ?"
    }
}