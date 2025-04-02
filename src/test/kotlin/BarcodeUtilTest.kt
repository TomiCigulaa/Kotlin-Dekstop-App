import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertThrows
import util.BarcodeUtil
import java.lang.IllegalArgumentException


class BarcodeUtilTest {
    // Test for geneerateCheckDigit()
    @Test
    fun testGenerateCheckDigit() {
        // "383000490021" -> check digit is 4
        val code12 = "383000490021"
        val expectedCheck = 4
        val actualCheck = BarcodeUtil.generateCheckDigit(code12)
        assertEquals(expectedCheck, actualCheck, "Check digit should be $expectedCheck for $code12")

        // "123456789012" -> check digit is 8
        val code12b = "123456789012"
        val actualCheck2 = BarcodeUtil.generateCheckDigit(code12b)
        val expectedCheck2 = 8
        assertEquals(expectedCheck2, actualCheck2, "Check digit should be $expectedCheck2 for $code12b")
    }

    // Tests for isBarcodeValid
    @Test
    fun testValidBarcode() {
        // correct EAN code
        val validEan = "3830004900214"
        assertTrue(BarcodeUtil.isBarcodeValid(validEan), "EAN-13 should be recognized as valid")

        // correct EAN code
        val validEan2 = "1234567890128"
        assertTrue(BarcodeUtil.isBarcodeValid(validEan2), "EAN-13 should  be recognized as valid")

        // correct EAN code
        val internalValid = "2111234002000"
        assertTrue(BarcodeUtil.isBarcodeValid(internalValid), "Internal code should be recognized as valid")
    }


    // Tests for isBarcodeValid()
    @Test
    fun testInvalidBarcode() {
        // Wrong length (not 13)
        val tooShort = "12345"
        assertThrows<java.lang.IllegalArgumentException> { BarcodeUtil.isBarcodeValid(tooShort) }


        // Non-digit characters
        val nonDigit = "ABC1234567890"
        assertThrows<java.lang.IllegalArgumentException> { BarcodeUtil.isBarcodeValid(nonDigit) }

        // Wrong EAN check digit
        val wrongEanCheck = "3830004900210"
        assertFalse(BarcodeUtil.isBarcodeValid(wrongEanCheck))

        // internal EAN code but wrong check digit
        val wrongInternalCheck = "2999999001234"
        assertFalse(BarcodeUtil.isBarcodeValid(wrongInternalCheck))

        // Iternal EAN code but wrong check digit
        val invalidPrefix = "3001234001234"
        assertFalse(BarcodeUtil.isBarcodeValid(invalidPrefix))
    }


     // Tests for generateInternalBarcode()
    @Test
    fun testGenerateInternalBarcode() {
         val department = 211
         val internalId = 6789
         val weight = 200

         val barcode = BarcodeUtil.generateInternalBarcode(department, internalId, weight)
         assertEquals(13, barcode.length, "Internal barcode must have 13 digits")
         assertTrue(barcode.startsWith("211"), "Must start with department=211")

         val deptStr = String.format("%03d", department)
         val idStr = String.format("%04d", internalId)
         val weightStr = String.format("%05d", weight)
         val partial12Digits = deptStr + idStr + weightStr

         // Last digit of barcode
         val actualCheckDigit = barcode.last().digitToInt()

         // Expected last digit
         val expectedCheckDigit = BarcodeUtil.generateCheckDigit(partial12Digits)
         assertEquals(expectedCheckDigit, actualCheckDigit, "Check digit should match")
    }


    //  Tests for parseInternalBarcode()

    @Test
    fun testParseInternalBarcode() {
        val department = 299
        val internalId = 1234
        val weight = 50
        // generated correct Iternal EAN code
        val code = BarcodeUtil.generateInternalBarcode(department, internalId, weight)

        // Parse Iternal code
        val (dept, id, w) = BarcodeUtil.parseInternalBarcode(code)

        // Check if Parsed is equal
        assertEquals(department, dept, "Department should match")
        assertEquals(internalId, id, "Internal ID should match")
        assertEquals(weight, w, "Weight should match")

    }
}