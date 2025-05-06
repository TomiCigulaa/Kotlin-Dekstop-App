import dao.mysql.MySqlItem
import util.BarcodeUtil
import util.DatabaseUtil
import java.math.BigDecimal
import java.nio.ByteBuffer
import java.sql.Connection
import java.sql.ResultSet
import java.sql.SQLException
import java.util.*
import kotlin.uuid.Uuid


fun main() {

    val department = 299
    val internalId = 1234
    val weight = 50
    // Let's generate a valid code for those parameters
    val code = BarcodeUtil.generateInternalBarcode(department, internalId, weight)

    println("Generated code: $code")

    // Parse it
    //assertThrows<IllegalArgumentException> {  val (dept, id, w) = BarcodeUtil.parseInternalBarcode(code)}
    val (dept, id, w) = BarcodeUtil.parseInternalBarcode(code)

    if(id == internalId && w == weight && dept == 299) println("Valid internal code: $code")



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
        //customer = "Janez Novak",
        cashier = "Ana Kovač"
    )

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
    val partialCheese = "383789654321"
    val eanCheese = partialCheese + BarcodeUtil.generateCheckDigit(partialCheese)
    val item4 = Item(
        name = "Cheese 250g",
        eanCode = eanCheese,
        price = BigDecimal("3.20"),
        discount = BigDecimal("0.15"),
        tax = BigDecimal("0.22"),
        amount = BigDecimal("1")
    )

    // For "Apples 1kg"
    val partialApples = "383159753456"
    val eanApples = partialApples + BarcodeUtil.generateCheckDigit(partialApples)
    val item5 = Item(
        name = "Apples 1kg",
        eanCode = eanApples,
        price = BigDecimal("1.80"),
        discount = BigDecimal("0.05"),
        tax = BigDecimal("0.09"),
        amount = BigDecimal("3")
    )

    // -------------------------------------------------------
    // EXAMPLES OF INTERNAL ITEMS
    // -------------------------------------------------------

    // 1) Create an internal item by specifying department, internalId, weight
    try {


        val internalItem1 = InternalItem(
            department = 211,                // e.g. department for fruit
            internalId = 6789,               // some internal ID
            weight = 200,                    // e.g. 200 grams
            name = "Banane (internal)",
            price = BigDecimal("0.60"),      // price for 200g bananas
            discount = BigDecimal("0.00"),
            amount = BigDecimal("1")
        )
    }catch (ex: IllegalArgumentException){
        println("Could not create internal item from code $: ${ex.message}")

    }
    // 2) Create an internal item from a known 13-digit code:
    // let's say code "2991234001005" is a valid internal code: prefix=299, ID=1234, weight=00100, check digit=5
    // if it's not correct
    val internalCode = "2991234001005"
    val internalItem2 = try {
        InternalItem.fromInternalCode(
            barcode = internalCode,
            name = "Rogljiček (internal)",
            price = BigDecimal("0.45")
        )
    } catch (ex: IllegalArgumentException) {
        println("Could not create internal item from code $internalCode: ${ex.message}")
        null
    }

    // Adding EAN items to the invoice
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

    val itemDao = MySqlItem()
   /* println("\n\n=== DATABASE TESTS ===\n")


    val barcode = "3838987654322"

    try {
        val foundItem: Item? = itemDao.getByBarcode(barcode)
        if (foundItem != null) {
            println("Found item: $foundItem")
        } else{
            println("Izdelek ni bil najden")
        }
    }catch (e: SQLException){
        println(e.message)
    }

    val name = "kruh"

    try {
        val foundItem1: Item? = itemDao.getByName(name)
        if (foundItem1 != null) {
            println("Found item: $foundItem1")
        } else{
            println("Izdelek ni bil najden")
        }
    }catch (e: SQLException){
        println(e.message)
    } */

    println("\n=== DATABASE INSERT TESTS ===\n")
    try {
        itemDao.insert(item1)
    }  catch (e: SQLException){
        println(e.message)
    }

    val nameMilk = "Milk 1L"

    try {
        val foundItem1: Item? = itemDao.getByName(nameMilk)
        if (foundItem1 != null) {
            println("Found item: $foundItem1")
        } else{
            println("Izdelek ni bil najden")
        }
    }catch (e: SQLException){
        println(e.message)
    }

   /* println("\n=== DATABASE DELETE TESTS ===\n")
    //println(item1.eanCode)
    try {
        val deleted = itemDao.delete(item1)
        println("Delete returned: $deleted")
    }catch (e: SQLException){
        println(e.message)
    }
*/
    println("\n=== DATABASE GET BY ID TESTS ===\n")

    try {
        val foundItem1: Item? = itemDao.getById(item1.id)
        if (foundItem1 != null) {
            println("Found item: $foundItem1")
        } else{
            println("Izdelek ni bil najden")
        }
    }catch (e: SQLException){
        println(e.message)
    }
}
