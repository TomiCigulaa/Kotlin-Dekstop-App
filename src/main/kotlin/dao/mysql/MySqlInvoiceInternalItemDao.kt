package dao.mysql

import InternalItem
import dao.InternalItemDao
import dao.InvoiceInternalItemDao
import util.DatabaseUtil
import util.UuidUtil
import java.sql.Connection
import java.util.*

class MySqlInvoiceInternalItemDao(private val internalItemDao: InternalItemDao = MySqlInternalItem()) : InvoiceInternalItemDao{

    override fun addInvoiceInternalItem(invoiceId: UUID, internalItemId: UUID, conn: Connection): Boolean {
            conn.prepareStatement(SQL_ADD_INTERNAL_ITEM).use { stmt ->
                stmt.setBytes(1, UuidUtil.uuidToBytes(invoiceId))
                stmt.setBytes(2, UuidUtil.uuidToBytes(internalItemId))
                return stmt.executeUpdate() == 1
            }
        return false
    }

    override fun removeAllInternalItemsForInvoice(invoiceId: UUID, conn: Connection): Boolean {
            conn.prepareStatement(SQL_DELETE_ALL_INTERNAL_ITEMS).use { stmt ->
                stmt.setBytes(1, UuidUtil.uuidToBytes(invoiceId))
                stmt.executeUpdate()
                return true
            }
        return false
    }

    override fun getInternalItemsForInvoice(invoiceId: UUID, conn: Connection): List<InternalItem> {
        val internalItems = mutableListOf<InternalItem>()
            conn.prepareStatement(SQL_GET_ALL_INTERNAL_ITEMS).use { stmt ->
                stmt.setBytes(1, UuidUtil.uuidToBytes(invoiceId))
                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        val internalItemIdBytes = rs.getBytes("iternal_item_id")
                        val internalItemId = UuidUtil.bytesToUuid(internalItemIdBytes)
                        internalItemDao.getById(internalItemId)?.let { internalItems.add(it) }
                    }
                }
            }

        return internalItems
    }


    companion object{
        private const val TABLE_NAME = "mydb.table1"
        private const val SQL_ADD_INTERNAL_ITEM = "INSERT INTO $TABLE_NAME (invoice_id, iternal_item_id) VALUES (?, ?)"
        private const val SQL_DELETE_ALL_INTERNAL_ITEMS = "DELETE FROM $TABLE_NAME WHERE invoice_id = ?"
        private const val SQL_GET_ALL_INTERNAL_ITEMS = "SELECT * FROM $TABLE_NAME WHERE invoice_id = ?"
    }
}