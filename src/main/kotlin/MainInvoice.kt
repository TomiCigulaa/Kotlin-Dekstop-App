import java.math.BigDecimal

fun main() {
    val invoice = Invoice()

    // Items
    val item1 = Item(
        name = "Mleko 1L",
        eanCode = "3838987654321",
        price = BigDecimal("1.50"),
        discount = BigDecimal("0.10"),
        tax = BigDecimal("0.22"),
        amount = BigDecimal("2") // 2 enoti
    )

    val item2 = Item(
        name = "Kruh",
        eanCode = "3831234567890",
        price = BigDecimal("0.80"),
        discount = BigDecimal("0.05"),
        tax = BigDecimal("0.09"),
        amount = BigDecimal("1") // 1 enota
    )

    val item3 = Item(
        name = "Jajca 10 kos",
        eanCode = "3835678901234",
        price = BigDecimal("2.50"),
        discount = BigDecimal("0.00"),
        tax = BigDecimal("0.09"),
        amount = BigDecimal("1") // 1 enota
    )

    val item4 = Item(
        name = "Sir 250g",
        eanCode = "3837896543210",
        price = BigDecimal("3.20"),
        discount = BigDecimal("0.15"), // 15% popusta
        tax = BigDecimal("0.22"), // 22% DDV
        amount = BigDecimal("1") // 1 enota
    )

    val item5 = Item(
        name = "Jabolka 1kg",
        eanCode = "3831597534562",
        price = BigDecimal("1.80"),
        discount = BigDecimal("0.05"), // 5% popusta
        tax = BigDecimal("0.09"), // 9% DDV
        amount = BigDecimal("3") // 3 kg
    )

    // add items to list
    invoice.addItem(item1)
    invoice.addItem(item2)
    invoice.addItem(item3)
    invoice.addItem(item4)
    invoice.addItem(item5)

    // Print invoice
    println("=== ORIGINAL INVOICE ===")
    invoice.print()

    // Remove one quantity of item (milk)
    invoice.removeItem(item1.id, BigDecimal("1"))

    // Remove more quantity of item than we have (bread)
    invoice.removeItem(item2.id, BigDecimal("3"))

    // Print invoice after updates
    println("\n=== UPDATED INVOICE ===")
    invoice.print()
}
