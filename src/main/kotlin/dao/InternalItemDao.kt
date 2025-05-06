package dao

import InternalItem

interface InternalItemDao : DaoCrud<InternalItem> {
    fun getByBarcode(barcode: String): InternalItem?
    fun getByName(internalId: String): InternalItem?
}