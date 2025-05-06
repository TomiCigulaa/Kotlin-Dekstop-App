package dao

import Company
import Invoice
import java.time.LocalDateTime

interface InvoiceDao : DaoCrud<Invoice> {
    fun findByCashier(cashier: String): Invoice?
    fun findByIssuer(issueDate: Company): Invoice?
}