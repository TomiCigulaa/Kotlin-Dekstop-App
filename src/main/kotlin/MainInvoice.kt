import java.math.BigDecimal

fun main() {
    // Create a company (issuer)
    val company = Company(
        name = "Trgovina d.o.o.",
        taxNumber = "SI12345678",
        registrationNumber = "1234567000",
        accountNumber = "SI56 1234 5678 9012 345",
        email = "info@trgovina.si",
        taxPayer = true  // Taxpayer
    )

    // Create an invoice with a non-empty customer and company
    val invoice = Invoice(
        issuer = company,
        customer = "Janez Novak",
        cashier = "Ana Kovač"
    )

    // Items
    val item1 = Item(
        name = "Milk 1L",
        eanCode = "3838987654321",
        price = BigDecimal("1.50"),
        discount = BigDecimal("0.10"),
        tax = BigDecimal("0.22"),
        amount = BigDecimal("2") // 2 units
    )

    val item2 = Item(
        name = "Bread",
        eanCode = "3831234567890",
        price = BigDecimal("0.80"),
        discount = BigDecimal("0.05"),
        tax = BigDecimal("0.09"),
        amount = BigDecimal("1") // 1 unit
    )

    val item3 = Item(
        name = "Eggs 10 pcs",
        eanCode = "3835678901234",
        price = BigDecimal("2.50"),
        discount = BigDecimal("0.00"),
        tax = BigDecimal("0.09"),
        amount = BigDecimal("1") // 1 unit
    )

    val item4 = Item(
        name = "Cheese 250g",
        eanCode = "3837896543210",
        price = BigDecimal("3.20"),
        discount = BigDecimal("0.15"), // 15% discount
        tax = BigDecimal("0.22"), // 22% VAT
        amount = BigDecimal("1") // 1 unit
    )

    val item5 = Item(
        name = "Apples 1kg",
        eanCode = "3831597534562",
        price = BigDecimal("1.80"),
        discount = BigDecimal("0.05"), // 5% discount
        tax = BigDecimal("0.09"), // 9% VAT
        amount = BigDecimal("3") // 3 kg
    )

    // Adding items to the invoice
    invoice.addItem(item1)
    invoice.addItem(item2)
    invoice.addItem(item3)
    invoice.addItem(item4)
    invoice.addItem(item5)

    // Print the original invoice
    println("=== ORIGINAL INVOICE ===")
    invoice.print()

    // Remove one unit of milk
    invoice.removeItem(item1.id, BigDecimal("1"))

    // Attempt to remove too much bread
    invoice.removeItem(item2.id, BigDecimal("3"))

    // Print the updated invoice
    println("\n=== UPDATED INVOICE ===")
    invoice.print()

    // Demonstrate the search method
    println("\n=== SEARCH EXAMPLES ===")
    println("Search 'Milk': ${invoice.search("Mleko")}")
    println("Search 'Janez': ${invoice.search("Janez")}")
    println("Search 'SI12345678': ${invoice.search("SI12345678")}")
    println("Search 'xyz': ${invoice.search("xyz")}")

}
