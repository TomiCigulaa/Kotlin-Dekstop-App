import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

class Item(
    val id: UUID = UUID.randomUUID(),
    name: String,
    eanCode: String,
    price: BigDecimal,
    discount: BigDecimal,
    tax: BigDecimal,
    amount: BigDecimal? = null
) {
    // Time of creation
    val created: LocalDateTime = LocalDateTime.now()
    // Time of last update
    var modified: LocalDateTime = LocalDateTime.now()
        private set

    // Update modified on change
    var name: String = name
        set(value) {
            field = value
            modified = LocalDateTime.now()
        }
    var eanCode: String = eanCode
        set(value) {
            field = value
            modified = LocalDateTime.now()
        }
    var price: BigDecimal = price
        set(value) {
            field = value
            modified = LocalDateTime.now()
        }
    var discount: BigDecimal = discount
        set(value) {
            field = value
            modified = LocalDateTime.now()
        }
    var tax: BigDecimal = tax
        set(value) {
            field = value
            modified = LocalDateTime.now()
        }
    var amount: BigDecimal? = amount
        set(value) {
            field = value
            modified = LocalDateTime.now()
        }

    // Calculate final amount with discount and tax
    // If [amount] is provided, it is considered in the calculation (default is 1 if `amount` is null).
    // It is expected that [discount] and [tax] are provided as fractions (e.g., 0.15 for 15%).
    fun calculateFinalPrice(): BigDecimal {
        // Base price after discount
        val discountedPrice = price.subtract(price.multiply(discount))
        // Price after adding tax to the discounted price
        val priceWithTax = discountedPrice.add(discountedPrice.multiply(tax))
        // Final price for the total quantity (if quantity is not provided, it defaults to 1)
        return if (amount != null) {
            priceWithTax.multiply(amount)
        } else {
            priceWithTax
        }
    }

    // Nice formatted output of the item (name, EAN, price, discount, tax, quantity, final price).
    override fun toString(): String {
        // Oblikovanje popusta in davka v odstotke za izpis
        val discountPct = discount.multiply(BigDecimal(100)).stripTrailingZeros().toPlainString() + "%"
        val taxPct = tax.multiply(BigDecimal(100)).stripTrailingZeros().toPlainString() + "%"
        val qty = amount ?: BigDecimal.ONE
        return "Item(name='$name', EAN='$eanCode', price=$price, discount=$discountPct, tax=$taxPct, quantity=$qty, finalPrice=${calculateFinalPrice()})"
    }
}