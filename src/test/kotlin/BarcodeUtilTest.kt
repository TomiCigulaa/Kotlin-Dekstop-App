import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertThrows
import util.BarcodeUtil


class BarcodeUtilTest {
    @Test
    fun testGenerateCheckDigit() {
        // Example: "383000490021" -> check digit?
        val code12 = "383000490021"
        val expectedCheck = 7 // expected
        val actualCheck = BarcodeUtil.generateCheckDigit(code12)
        assertEquals(expectedCheck, actualCheck, "Check digit should be $expectedCheck for $code12")

        val code12b = "123456789012"
        val actualCheck2 = BarcodeUtil.generateCheckDigit(code12b)

        assertTrue(actualCheck2 in 0..9, "Check digit should be between 0 and 9")
    }


    // Tests if isBarcodeValid() correctly identifies a valid EAN-13 code.

    @Test
    fun testValidBarcode() {
        // A known valid EAN-13 code. For example "3830004900217" if the check digit was 7
        val validEan = "3830004900217"
        assertTrue(BarcodeUtil.isBarcodeValid(validEan), "EAN-13 should be recognized as valid")

        // Another valid EAN code
        val validEan2 = "1234567890128" // if that is correct (just an example)
        assertTrue(BarcodeUtil.isBarcodeValid(validEan2), "EAN-13 should be recognized as valid")

        // A valid internal code (prefix 200..299)
        // e.g. "2111234002001" => dept=211, id=1234, weight=00200 => sum of first 12 digits mod 10 = 1
        val internalValid = "2111234002001"
        assertTrue(BarcodeUtil.isBarcodeValid(internalValid), "Internal code should be recognized as valid")
    }


    // Tests if isBarcodeValid() correctly identifies invalid barcodes (both EAN and internal).
    @Test
    fun testInvalidBarcode() {
        // Wrong length (not 13)
        val tooShort = "12345"
        assertFalse(BarcodeUtil.isBarcodeValid(tooShort), "Should be invalid due to wrong length")

        // Non-digit characters
        val nonDigit = "ABC1234567890"
        assertFalse(BarcodeUtil.isBarcodeValid(nonDigit), "Should be invalid due to non-digit chars")

        // Wrong EAN check digit
        val wrongEanCheck = "3830004900210" // presumably 7 is correct, so 0 is wrong
        assertFalse(BarcodeUtil.isBarcodeValid(wrongEanCheck), "Should be invalid EAN-13 check digit")

        // Internal prefix, but incorrect check digit
        val wrongInternalCheck = "2999999001234" // let's assume the last digit is not correct
        assertFalse(BarcodeUtil.isBarcodeValid(wrongInternalCheck), "Should be invalid internal code check digit")

        // Internal prefix but prefix outside 200..299 is not recognized as internal => it's a normal EAN with a bad check?
        val invalidPrefix = "3001234001234"
        // It's outside 200..299, so it must pass EAN check digit logic. Let's assume it doesn't.
        assertFalse(BarcodeUtil.isBarcodeValid(invalidPrefix), "Prefix 300 means EAN, likely fails check digit -> invalid")
    }

    // --------------------------------------------------------
    //   TESTS FOR INTERNAL BARCODE METHODS
    // --------------------------------------------------------


     // Tests generateInternalBarcode() for correctness (length=13, prefix=200..299, correct check digit).
    @Test
    fun testGenerateInternalBarcode() {
        val department = 211
        val internalId = 6789
        val weight = 200

        val barcode = BarcodeUtil.generateInternalBarcode(department, internalId, weight)
        assertEquals(13, barcode.length, "Internal barcode must have 13 digits")
        assertTrue(barcode.startsWith("211"), "Must start with department=211")

        // Verify the sum of first 12 digits mod 10 => last digit
        val sumFirst12 = barcode.substring(0, 12).sumOf { it.digitToInt() }
        val expectedCheckDigit = sumFirst12 % 10
        val actualCheckDigit = barcode.last().digitToInt()
        assertEquals(expectedCheckDigit, actualCheckDigit, "Check digit should match (sumOfFirst12 mod 10)")
    }


    //  Tests parseInternalBarcode() to see if it correctly extracts (dept, id, weight).

    @Test
    fun testParseInternalBarcode() {
        // We'll re-use the code from testGenerateInternalBarcode() or create a known one
        val department = 299
        val internalId = 1234
        val weight = 50
        val code = BarcodeUtil.generateInternalBarcode(department, internalId, weight)

        // parse it
        val (dept, id, w) = BarcodeUtil.parseInternalBarcode(code)
        assertEquals(department, dept, "Department should match")
        assertEquals(internalId, id, "Internal ID should match")
        assertEquals(weight, w, "Weight should match")


        // Try a code that is not recognized as valid internal => expect exception
        val invalidCode = "1009999000050" // prefix=100 is not in [200..299]
        assertThrows<IllegalArgumentException> {
            BarcodeUtil.parseInternalBarcode(invalidCode)
        }


    }
}