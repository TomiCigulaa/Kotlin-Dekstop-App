import java.math.BigDecimal
import java.util.*

class Items : LinkedHashMap<UUID, Item>(), Searchable  {

    // History of changes remove/add
    private val changeHistory: MutableList<String> = mutableListOf()

    // Add item, if exist adds more quantity
    fun addItem(item: Item) {
        if (containsKey(item.id)) {
            val existingItem = get(item.id)!!
            existingItem.amount = existingItem.amount?.add(item.amount ?: BigDecimal.ONE)
        } else {
            put(item.id, item)
        }
        // Write updates into history
        changeHistory.add("ADD: ${item.name} (${item.amount} piece)")
    }


    // Remove item or decrease quantity
    // If quantity == 0 (remove item from list)
    // If item don't exist or quantity is to big (IllegalStateException)

    fun removeItem(id: UUID, quantity: BigDecimal) {
        val item = get(id) ?: throw IllegalStateException("The item with this ID is not on the invoice..")

        val currentAmount = item.amount ?: BigDecimal.ONE
        if (currentAmount < quantity) {
            throw IllegalStateException("You cannot remove more units ($quantity), than available. ($currentAmount).")
        }

        val newAmount = currentAmount.subtract(quantity)
        if (newAmount > BigDecimal.ZERO) {
            item.amount = newAmount
        } else {
            remove(id)
        }

        // Write updates into history
        changeHistory.add("Removed: ${item.name} (${quantity} piece)")
    }

    // Returns total amount of al items
    fun calculateTotal(): BigDecimal {
        return values.fold(BigDecimal.ZERO) { total, item ->
            total.add(item.calculateFinalPrice())
        }
    }

    // Return history of changes
    fun getChangeHistory(): List<String> = changeHistory

    // Returns list of all items
    fun getItems(): List<Item> = values.toList()

    // Search if any of variables have value == query
    override fun search(query: String): Boolean {
        if(query.isEmpty())
            return false
        return changeHistory.contains(query)
    }
}