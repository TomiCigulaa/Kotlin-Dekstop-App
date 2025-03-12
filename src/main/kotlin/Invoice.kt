import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

class Invoice(
    val id: UUID = UUID.randomUUID(),
    val items: Items = Items(),
    issuedDate: LocalDateTime = LocalDateTime.now()
) {
    var issuedDate: LocalDateTime = issuedDate
        set(value) {
            field = value
            modified = LocalDateTime.now()
        }
    val created: LocalDateTime = LocalDateTime.now()
    var modified: LocalDateTime = LocalDateTime.now()
        private set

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
}