import java.math.BigDecimal

class Company(
    var name: String,
    var taxNumber: String,
    var registrationNumber: String,
    var accountNumber: String,
    var email: String,
    var taxPayer: Boolean
) : Searchable{
    // Search if any of variables have value == query
    override fun search(query: String): Boolean {
        if(query.isEmpty())
            return false
        return name.contains(query, ignoreCase = true) ||
                taxNumber.contains(query, ignoreCase = true) ||
                registrationNumber.contains(query, ignoreCase = true) ||
                accountNumber.contains(query, ignoreCase = true) ||
                email.contains(query, ignoreCase = true) ||
                taxPayer.toString() == query
    }
    override fun toString(): String {
        return "Company(name='$name', tax number='$taxNumber', registration number='$registrationNumber', account number='$accountNumber', email='$email', tax payer='$taxPayer')"
    }
}