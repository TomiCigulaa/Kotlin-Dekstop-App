package dao

import InternalItem
import Item
import java.sql.Connection
import java.util.*

interface InvoiceInternalItemDao {
    fun addInvoiceInternalItem(invoiceId: UUID, internalItemId: UUID, conn: Connection): Boolean
    fun removeAllInternalItemsForInvoice(invoiceId: UUID, conn: Connection): Boolean
    fun getInternalItemsForInvoice(invoiceId: UUID, conn: Connection): List<InternalItem>
}