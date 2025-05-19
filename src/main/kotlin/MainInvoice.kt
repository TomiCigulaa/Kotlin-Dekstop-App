import dao.mysql.MySqlItem
import util.BarcodeUtil
import util.DatabaseUtil
import java.math.BigDecimal
import java.nio.ByteBuffer
import java.sql.Connection
import java.sql.ResultSet
import java.sql.SQLException
import java.time.LocalDateTime
import java.util.*
import kotlin.uuid.Uuid
import dao.mysql.*


fun main() {

    println("Začetek demonstracije DAO operacij")


    val companyDao = MySqlCompany()
    val itemDao = MySqlItem()
    val internalItemDao = MySqlInternalItem()
    val invoiceDao = MySqlInvoice(companyDao, itemDao, internalItemDao)


    val company1 = Company(
        name = "Trgovina Alfa d.o.o.",
        taxNumber = "SI12345678",
        registrationNumber = "1234567000",
        accountNumber = "SI56 1234 5678 9012 345",
        email = "info@trgovina-alfa.si",
        taxPayer = true
    )

    val company2 = Company(
        name = "Dobavitelj Beta d.o.o.",
        taxNumber = "SI87654321",
        registrationNumber = "2345678001",
        accountNumber = "SI56 9876 5432 1098 765",
        email = "kontakt@dobavitelj-beta.si",
        taxPayer = true
    )


    val partialMilk = "383898765432"
    val eanMilk = partialMilk + BarcodeUtil.generateCheckDigit(partialMilk)
    val itemMilk = Item(
        name = "Mleko 1L",
        eanCode = eanMilk,
        price = BigDecimal("1.50"),
        discount = BigDecimal("0.10"),
        tax = BigDecimal("0.22"),
        amount = BigDecimal("2")
    )

    val partialBread = "383123456789"
    val eanBread = partialBread + BarcodeUtil.generateCheckDigit(partialBread)
    val itemBread = Item(
        name = "Kruh",
        eanCode = eanBread,
        price = BigDecimal("0.80"),
        discount = BigDecimal("0.05"),
        tax = BigDecimal("0.09"),
        amount = BigDecimal("1")
    )


    val internalItemBananas = InternalItem(
        department = 211,
        internalId = 6789,
        weight = 200,
        name = "Banane (notranje)",
        price = BigDecimal("0.60"),
        discount = BigDecimal.ZERO,
        amount = BigDecimal("1")
    )

    val internalItemApples = InternalItem(
        department = 211,
        internalId = 6790,
        weight = 300,
        name = "Jabolka (notranja)",
        price = BigDecimal("0.45"),
        discount = BigDecimal.ZERO,
        amount = BigDecimal("1")
    )


    lateinit var invoice1: Invoice
    lateinit var invoice2: Invoice



    // Inserting data into Data Base
    println("\n--- VSTAVLJANJE PODATKOV (PODJETJA, ARTIKLI, NATO RAČUNI Z ARTIKLI) ---")
    var success: Boolean

    try {
        println("Vstavljanje Podjetja 1: ${company1.name}")
        success = companyDao.insert(company1)
        println("Uspeh: $success. ID: ${company1.id}")
        if (!success) { println("Napaka pri vstavljanju Podjetja 1."); return }


        println("Vstavljanje Podjetja 2: ${company2.name}")
        success = companyDao.insert(company2)
        println("Uspeh: $success. ID: ${company2.id}")
        if (!success) { println("Napaka pri vstavljanju Podjetja 2."); return }

        println("Vstavljanje Artikla Mleko: ${itemMilk.name}")
        success = itemDao.insert(itemMilk)
        println("Uspeh: $success. ID: ${itemMilk.id}, EAN: ${itemMilk.eanCode}")
        if (!success) { println("Napaka pri vstavljanju Artikla Mleko."); return }

        println("Vstavljanje Artikla Kruh: ${itemBread.name}")
        success = itemDao.insert(itemBread)
        println("Uspeh: $success. ID: ${itemBread.id}, EAN: ${itemBread.eanCode}")
        if (!success) { println("Napaka pri vstavljanju Artikla Kruh."); return }

        println("Vstavljanje Notranjega Artikla Banane: ${internalItemBananas.name}")
        success = internalItemDao.insert(internalItemBananas)
        println("Uspeh: $success. ID: ${internalItemBananas.id}, EAN: ${internalItemBananas.eanCode}")
        if (!success) { println("Napaka pri vstavljanju Notranjega Artikla Banane."); return }

        println("Vstavljanje Notranjega Artikla Jabolka: ${internalItemApples.name}")
        success = internalItemDao.insert(internalItemApples)
        println("Uspeh: $success. ID: ${internalItemApples.id}, EAN: ${internalItemApples.eanCode}")
        if (!success) { println("Napaka pri vstavljanju Notranjega Artikla Jabolka."); return }


        invoice1 = Invoice(
            issuer = company1,
            customer = company2,
            cashier = "Ana Kovač",
            issuedDate = LocalDateTime.now()
        )
        // Adding item to Invoice
        invoice1.addItem(itemMilk)
        invoice1.addItem(internalItemBananas)

        println("Vstavljanje Računa 1 (ID: ${invoice1.id}) z artikli: ${invoice1.items.getItems().joinToString { it.name }}")
        success = invoiceDao.insert(invoice1)
        println("Uspeh vstavljanja Računa 1: $success")
        if (!success) { println("Napaka pri vstavljanju Računa 1."); return }

        invoice2 = Invoice(
            issuer = company1,
            customer = company2,
            cashier = "Maja Horvat",
            issuedDate = LocalDateTime.now().minusDays(1)
        )
        invoice2.addItem(itemBread)
        invoice2.addItem(itemMilk)
        invoice2.addItem(internalItemApples)


        println("Vstavljanje Računa 2 (ID: ${invoice2.id}) z artikli: ${invoice2.items.getItems().joinToString { it.name }}")
        success = invoiceDao.insert(invoice2)
        println("Uspeh vstavljanja Računa 2: $success")
        if (!success) { println("Napaka pri vstavljanju Računa 2."); return }

    } catch (e: SQLException) {
        println("SQL Napaka pri vstavljanju podatkov v bazo: ${e.message}")
        println("Preverite, ali so tabele prazne pred zagonom in ali so UNIQUE omejitve pravilno nastavljene.")
        return
    } catch (e: Exception) {
        println("Splošna napaka med vstavljanjem: ${e.message}")
        e.printStackTrace() // Za lažje iskanje napak
        return
    }


    // Get data from database
    println("\n--- BRANJE PODATKOV (VKLJUČNO Z ARTIKLI NA RAČUNIH) ---")

    try {
        val retrievedCompany1 = companyDao.getById(company1.id)
        println("Prebrano Podjetje 1 po ID (${company1.id}): ${retrievedCompany1?.name ?: "Ni najdeno"}")

        val retrievedCompany2ByRegNum = companyDao.getByRegistrationNumber(company2.registrationNumber)
        println("Prebrano Podjetje 2 po reg. št. ('${company2.registrationNumber}'): ${retrievedCompany2ByRegNum?.name ?: "Ni najdeno"}")


        val retrievedItemMilk = itemDao.getById(itemMilk.id)
        println("Prebran Artikel Mleko po ID (${itemMilk.id}): ${retrievedItemMilk?.name ?: "Ni najdeno"}")

        val retrievedItemBreadByEan = itemDao.getByBarcode(itemBread.eanCode)
        println("Prebran Artikel Kruh po EAN ('${itemBread.eanCode}'): ${retrievedItemBreadByEan?.name ?: "Ni najdeno"}")


        val retrievedInternalBananas = internalItemDao.getById(internalItemBananas.id)
        println("Prebran Notranji Artikel Banane po ID (${internalItemBananas.id}): ${retrievedInternalBananas?.name ?: "Ni najdeno"}")

        val retrievedInternalApplesByEan = internalItemDao.getByBarcode(internalItemApples.eanCode)
        println("Prebran Notranji Artikel Jabolka po EAN ('${internalItemApples.eanCode}'): ${retrievedInternalApplesByEan?.name ?: "Ni najdeno"}")


        val retrievedInvoice1 = invoiceDao.getById(invoice1.id)
        println("Prebran Račun 1 po ID (${invoice1.id}):")
        retrievedInvoice1?.let {
            println("  Izdajatelj: ${it.issuer.name}, Prejemnik: ${it.customer?.name ?: "N/A"}, Blagajnik: ${it.cashier}")
            println("  Artikli na računu 1 (${it.items.getItems().size}):")
            it.items.getItems().forEach { item ->
                println("    - ${item.name} (ID: ${item.id}, Tip: ${item::class.simpleName}, Količina: ${item.amount ?: "N/A"})")
            }
            if (it.items.getItems().isEmpty()) println("    (Brez artiklov)")
        } ?: println("  Račun 1 ni bil najden.")

        val retrievedInvoice2 = invoiceDao.getById(invoice2.id)
        println("Prebran Račun 2 po ID (${invoice2.id}):")
        retrievedInvoice2?.let {
            println("  Izdajatelj: ${it.issuer.name}, Prejemnik: ${it.customer?.name ?: "N/A"}, Blagajnik: ${it.cashier}")
            println("  Artikli na računu 2 (${it.items.getItems().size}):")
            it.items.getItems().forEach { item ->
                println("    - ${item.name} (ID: ${item.id}, Tip: ${item::class.simpleName}, Količina: ${item.amount ?: "N/A"})")
            }
            if (it.items.getItems().isEmpty()) println("    (Brez artiklov)")
        } ?: println("  Račun 2 ni bil najden.")


        println("\n--- VSI ZAPISI IZ BAZ ---")
        println("\nVsa Podjetja:")
        companyDao.getAll().forEach { println("  ${it.name} (Reg: ${it.registrationNumber})") }

        println("\nVsi Artikli (Item):")
        itemDao.getAll().forEach { println("  ${it.name} (EAN: ${it.eanCode})") }

        println("\nVsi Notranji Artikli (InternalItem):")
        internalItemDao.getAll().forEach { println("  ${it.name} (EAN: ${it.eanCode}, IntID: ${it.internalId})") }

        // All Invoices
        println("\nVsi Računi (z njihovimi artikli):")
        invoiceDao.getAll().forEach { inv ->
            println("  Račun ID: ${inv.id}, Izdajatelj: ${inv.issuer.name}, Blagajnik: ${inv.cashier}")
            println("    Artikli (${inv.items.getItems().size}):")
            inv.items.getItems().forEach { item ->
                println("      - ${item.name} (Tip: ${item::class.simpleName}, Količina: ${item.amount ?: "N/A"})")
            }
            if (inv.items.getItems().isEmpty()) println("      (Brez artiklov)")
            println("    ---")
        }

    } catch (e: SQLException) {
        println("Napaka pri branju podatkov iz baze: ${e.message}")
    } catch (e: Exception) {
        println("Splošna napaka med branjem: ${e.message}")
        e.printStackTrace()
    }

    //invoiceDao.delete(invoice1)

    println("\nDemonstracija končana.")
}
