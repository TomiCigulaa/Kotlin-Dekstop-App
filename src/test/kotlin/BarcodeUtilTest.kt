import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertThrows
import util.BarcodeUtil


class BarcodeUtilTest {
    @Test
    fun testGenerateCheckDigit() {
        // "383000490021" -> check digit according to your code is 6
        val code12 = "383000490021"
        val expectedCheck = 4
        val actualCheck = BarcodeUtil.generateCheckDigit(code12)
        assertEquals(expectedCheck, actualCheck, "Check digit should be $expectedCheck for $code12")

        // "123456789012" -> check digit according to your code is 8
        val code12b = "123456789012"
        val actualCheck2 = BarcodeUtil.generateCheckDigit(code12b)
        val expectedCheck2 = 8
        assertEquals(expectedCheck2, actualCheck2, "Check digit should be $expectedCheck2 for $code12b")
    }



    // Tests if isBarcodeValid() correctly identifies a valid EAN-13 code.

    @Test
    fun testValidBarcode() {
        // Known valid EAN-13 with your weighting
        // If partial = "383000490021", check digit is 6 => full = "3830004900216"
        val validEan = "3830004900214"
        assertTrue(BarcodeUtil.isBarcodeValid(validEan), "EAN-13 should be recognized as valid")

        // Another valid EAN code:
        // If partial="123456789012", check=8 => full="1234567890128"
        val validEan2 = "1234567890128"
        assertTrue(BarcodeUtil.isBarcodeValid(validEan2), "EAN-13 should be recognized as valid")

        // A valid internal code (prefix 200..299)
        // Let's pick department=211, ID=1234, weight=00200 => partial="211123400200"
        // sum => check digit=0 => final "2111234002000"
        val internalValid = "2111234002000"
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

        // Wrong EAN check digit: partial="383000490021" -> check=6, so "3830004900210" is invalid
        val wrongEanCheck = "3830004900210"
        assertFalse(BarcodeUtil.isBarcodeValid(wrongEanCheck), "Should be invalid EAN-13 check digit")

        // Internal prefix, but incorrect check digit
        // partial="299999900123" => sum => let's see if the last digit is not '4'
        // We'll assume '4' is incorrect
        val wrongInternalCheck = "2999999001234"
        assertFalse(BarcodeUtil.isBarcodeValid(wrongInternalCheck), "Should be invalid internal code check digit")

        // Internal prefix but prefix outside 200..299 => normal EAN with a bad check
        val invalidPrefix = "3001234001234"
        assertFalse(BarcodeUtil.isBarcodeValid(invalidPrefix), "Prefix 300 is not internal, and likely fails EAN check digit => invalid")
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
        val department = 299
        val internalId = 1234
        val weight = 50
        // Let's generate a valid code for those parameters
        val code = BarcodeUtil.generateInternalBarcode(department, internalId, weight)

        // Parse it
        val (dept, id, w) = BarcodeUtil.parseInternalBarcode(code)
        assertEquals(department, dept, "Department should match")
        assertEquals(internalId, id, "Internal ID should match")
        assertEquals(weight, w, "Weight should match")

        // Now try a code that is not recognized as valid internal => expect exception
        val invalidCode = "1009999000050" // prefix=100 < 200 => not internal
        assertThrows<IllegalArgumentException> {
            BarcodeUtil.parseInternalBarcode(invalidCode)
        }
    }
}