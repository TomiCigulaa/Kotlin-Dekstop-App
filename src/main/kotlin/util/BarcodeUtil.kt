package util

import androidx.compose.runtime.internal.illegalDecoyCallException

object BarcodeUtil {
    fun isBarcodeValid(barcode: String): Boolean {
        // Validate input: must be exactly 12 digits
        if (barcode.length != 13 || !barcode.all { it.isDigit() }) {
            throw IllegalArgumentException("Input needs to be exactly 13 numbers ")
        }

        var sum = 0
        // Each digit is multiplied by its corresponding weight (1 for odd positions, 3 for even positions, counting from the left)
        for (i in 0 until 13) {
            val digit = barcode[i] - '0' // Convert char digit to Int
            val weight = if ((i + 1) % 2 == 1) 1 else 3 // Položaji so 1,2,3,... od leve
            sum += digit * weight
        }
        return sum % 10 == 0
    }
    fun generateCheckDigit(barcode: String): Int {
        // Validate input: must be exactly 12 digits
        if (barcode.length != 12 || !barcode.all { it.isDigit() }) {
            throw IllegalArgumentException("Input needs to be exactly 12 numbers ")
        }

        var sum = 0
        for (i in 0 until 12) {
            val digit = barcode[i] - '0' // Convert char digit to Int
            val weight = if ((i + 1) % 2 == 1) 1 else 3 // Weight alternates 1 (odd) and 3 (even)
            sum += digit * weight // Add weighted digit to the sum
        }
        val checkDigit = (10 - (sum % 10)) % 10
        return checkDigit // Convert Int back to Char digit
    }


    fun generateInternalBarcode(department: Int, internalId: Int, weight: Int): String {
        require(department in 200..299) { "Department must be in range 200..299." } // Validate department range

        val deptStr = String.format("%03d", department)   // Format department as 3 digits
        val idStr = String.format("%04d", internalId)     // Format ID as 4 digits
        val weightStr = String.format("%05d", weight)     // Format weight as 5 digits

        val partial = deptStr + idStr + weightStr         // Concatenate first 12 digits
        val sumOfFirst12 = partial.sumOf { it.digitToInt() } // Sum of digits for check
        val checkDigit = sumOfFirst12 % 10                // Check digit is sum % 10

        return partial + checkDigit                       // Return full 13-digit code
    }

    fun parseInternalBarcode(barcode: String): Triple<Int, Int, Int> {
        if (!isBarcodeValid(barcode)) {
            throw IllegalArgumentException("Invalid internal barcode (verification failed).") // Throw if not valid
        }
        val department = barcode.substring(0, 3).toInt()  // Extract department (first 3 digits)
        if (department !in 200..299) {
            throw IllegalArgumentException("This is not an internal code (first 3 digits not in 200..299).") // Check range
        }
        val internalId = barcode.substring(3, 7).toInt()  // Extract internal ID (next 4 digits)
        val weight = barcode.substring(7, 12).toInt()     // Extract weight (next 5 digits)

        return Triple(department, internalId, weight)     // Return (department, internalId, weight)
    }
}