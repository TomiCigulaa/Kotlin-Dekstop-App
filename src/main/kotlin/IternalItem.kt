import util.BarcodeUtil
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

class InternalItem(
    // New fields
    val department: Int,
    val internalId: Int,
    val weight: Int,

    // Required parameters for Item
    name: String,
    price: BigDecimal,
    discount: BigDecimal = BigDecimal.ZERO,
    taxOverride: BigDecimal? = null,
    amount: BigDecimal = BigDecimal.ONE, // Quantity - default 1, depends on usage
    created: LocalDateTime = LocalDateTime.now(),
    modified: LocalDateTime = LocalDateTime.now(),
    id: UUID = UUID.randomUUID()
) : Item(
    name = name,
    eanCode = generateInternalEanCode(department, internalId, weight), // Generate internal code
    price = price,
    discount = discount,
    tax =  taxOverride ?: BigDecimal("0.095"), // Mandatory 9.5% tax
    amount = amount,
    id = id
) {

    init {
        // The parent Item will validate isBarcodeValid(eanCode) in init.
        // If it doesn't match (13 digits, prefix 200..299, valid check digit), an exception is thrown.
    }

    override fun toString(): String {
        return "InternalItem(name='$name', eanCode='$eanCode', " +
                "dept=$department, internalId=$internalId, weight=$weight g, " +
                "price=$price, discount=$discount, tax=$tax, amount=$amount, finalPrice=${calculateFinalPrice()})"
    }

    companion object {

        private fun generateInternalEanCode(dept: Int, intId: Int, w: Int): String {
            return BarcodeUtil.generateInternalBarcode(dept, intId, w)
        }

        fun fromInternalCode(
            barcode: String,
            name: String = "Unknown item",
            price: BigDecimal = BigDecimal.ZERO,
            discount: BigDecimal = BigDecimal.ZERO,
            amount: BigDecimal = BigDecimal.ONE
        ): InternalItem {
            val (dept, intId, w) = BarcodeUtil.parseInternalBarcode(barcode)
            return InternalItem(
                department = dept,
                internalId = intId,
                weight = w,
                name = name,
                price = price,
                discount = discount,
                amount = amount
            )
        }
    }
}
