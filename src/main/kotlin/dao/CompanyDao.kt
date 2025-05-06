package dao

import Company

interface CompanyDao : DaoCrud<Company> {
    fun getByName(name: String): Company?
    fun getByRegistrationNumber(registrationNumber: String): Company?
}