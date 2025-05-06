import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

class Invoice(
    val id: UUID = UUID.randomUUID(),
    val items: Items = Items(),
    val issuer: Company,
    val customer: Company? = null,
    val cashier: String,
    issuedDate: LocalDateTime,
    // Time of creation
    var created: LocalDateTime = LocalDateTime.now(),
    // Time of last update
    var modified: LocalDateTime = LocalDateTime.now(),
): Searchable {
   var issuedDate: LocalDateTime = issuedDate
        set(value) {
            field = value
            modified = LocalDateTime.now()
        }

    // Calculates the total amount of the invoice by summing up all final item prices.
    fun calculateTotal(): BigDecimal {
        return items.calculateTotal()
    }

    // Prints the entire invoice to the console (invoice details, all items, and the total amount).
    fun print() {
        println("Invoice ID: $id")
        println("Issued date: $issuedDate")
        println("Created: $created | Last modified: $modified")
        println("Items:")
        for (item in items.getItems()) {
            println("  - $item")
        }
        println("Total: ${calculateTotal()} €")

        // Print change history
        println("\n=== Change History ===")
        items.getChangeHistory().forEach { println(it) }
    }

    // Additional methods for managing items directly through the invoice (also update `modified`).

    // Adds [item] to the invoice and updates the last modification time.
    fun addItem(item: Item) {
        items.addItem(item)
        modified = LocalDateTime.now()
    }

    // Removes an item with the specified [id] and given quantity, then updates the last modification time.
    fun removeItem(id: UUID, quantity: BigDecimal) {
        try {
            items.removeItem(id, quantity)
            modified = LocalDateTime.now()
        } catch (e: IllegalStateException) {
            println("Error with removing item: ${e.message}")
        }
    }

    // Search if any of variables have value == query
    override fun search(query: String): Boolean {
        if(query.isEmpty())
            return false
        return id.toString().contains(query, ignoreCase = true) ||
                items.search(query) ||
                issuer.search(query) ||
                customer?.search(query) == true  ||
                cashier.contains(query, ignoreCase = true) ||
                issuedDate.toString().contains(query, ignoreCase = true) ||
                created.toString().contains(query, ignoreCase = true) ||
                modified.toString().contains(query, ignoreCase = true)

    }
}