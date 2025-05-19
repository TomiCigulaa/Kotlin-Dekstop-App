package dao

import Invoice
import Item
import java.sql.Connection
import java.util.*

interface InvoiceItemDao {
    fun addInvoice(invoiceId: UUID, itemId: UUID, conn: Connection): Boolean
    fun removeAllItemsForInvoice(invoiceId: UUID, conn: Connection): Boolean
    fun getItemsForInvoice(invoiceId: UUID, conn: Connection): List<Item>
}