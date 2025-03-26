import util.BarcodeUtil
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

    // -------------------------------------------------------
    // Generate valid EAN-13 codes by:
    //   1) Taking a 12-digit partial string
    //   2) Calculating the check digit using BarcodeUtil.generateCheckDigit
    //   3) Appending it to form the final 13-digit code
    // -------------------------------------------------------

    // For "Milk 1L"
    val partialMilk = "383898765432"
    val eanMilk = partialMilk + BarcodeUtil.generateCheckDigit(partialMilk)
    val item1 = Item(
        name = "Milk 1L",
        eanCode = eanMilk,
        price = BigDecimal("1.50"),
        discount = BigDecimal("0.10"),
        tax = BigDecimal("0.22"),
        amount = BigDecimal("2") // 2 units
    )

    // For "Bread"
    // Original: "3831234567890" had 13 digits but invalid check digit.
    // We'll drop the last digit and recalc.
    val partialBread = "383123456789"
    val eanBread = partialBread + BarcodeUtil.generateCheckDigit(partialBread)
    val item2 = Item(
        name = "Bread",
        eanCode = eanBread,
        price = BigDecimal("0.80"),
        discount = BigDecimal("0.05"),
        tax = BigDecimal("0.09"),
        amount = BigDecimal("1") // 1 unit
    )

    // For "Eggs 10 pcs"
    // Original: "3835678901234" was invalid; let's fix:
    val partialEggs = "383567890123"
    val eanEggs = partialEggs + BarcodeUtil.generateCheckDigit(partialEggs)
    val item3 = Item(
        name = "Eggs 10 pcs",
        eanCode = eanEggs,
        price = BigDecimal("2.50"),
        discount = BigDecimal("0.00"),
        tax = BigDecimal("0.09"),
        amount = BigDecimal("1") // 1 unit
    )

    // For "Cheese 250g"
    // Original: "3837896543210" → let's fix:
    val partialCheese = "383789654321"
    val eanCheese = partialCheese + BarcodeUtil.generateCheckDigit(partialCheese)
    val item4 = Item(
        name = "Cheese 250g",
        eanCode = eanCheese,
        price = BigDecimal("3.20"),
        discount = BigDecimal("0.15"), // 15% discount
        tax = BigDecimal("0.22"),      // 22% VAT
        amount = BigDecimal("1")       // 1 unit
    )

    // For "Apples 1kg"
    // Original: "3831597534562" → let's fix:
    val partialApples = "383159753456"
    val eanApples = partialApples + BarcodeUtil.generateCheckDigit(partialApples)
    val item5 = Item(
        name = "Apples 1kg",
        eanCode = eanApples,
        price = BigDecimal("1.80"),
        discount = BigDecimal("0.05"), // 5% discount
        tax = BigDecimal("0.09"),      // 9% VAT
        amount = BigDecimal("3")       // 3 kg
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
