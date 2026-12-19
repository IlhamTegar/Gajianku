package com.zeichi01.gajianku.domain

data class SupportedBank(
    val displayName: String,
    val packageNames: Set<String>
)

object SupportedBanks {
    val all = listOf(
        SupportedBank("BCA", setOf("com.bca")),
        SupportedBank("Mandiri", setOf("com.bankmandiri.mandiri")),
        SupportedBank("BRI", setOf("id.co.bri.brimo")),
        SupportedBank("GoPay", setOf("com.gojek.gopay")),
        SupportedBank("DANA", setOf("id.dana"))
    )

    fun displayNameForPackage(packageName: String): String? =
        if (packageName == "com.android.shell") {
            "BCA"
        } else {
            all.firstOrNull { packageName in it.packageNames }?.displayName
        }

    fun packageNamesForUserSelection(): List<String> =
        all.map { it.displayName }
}
