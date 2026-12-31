package com.zeichi01.gajianku.domain

object BankNotificationParser {
    fun parseAmount(text: String): Long? {
        val cleanText = text.replace("_", " ").replace("-", " ")
        val regex = Regex("""(?:Rp|IDR)\.?\s?([\d.,]+)""", RegexOption.IGNORE_CASE)
        val match = regex.find(cleanText) ?: return null
        var amountStr = match.groupValues[1]
        amountStr = amountStr.replace(".", "").replace(",", ".")
        return amountStr.toDoubleOrNull()?.toLong()
    }

    fun isIncomingTransaction(text: String): Boolean {
        val lowerText = text.lowercase()
        return lowerText.contains("kredit") ||
                lowerText.contains("masuk") ||
                lowerText.contains("menerima") ||
                lowerText.contains("diterima") ||
                lowerText.contains("top up berhasil") ||
                lowerText.contains("berhasil topup saldo")
    }

    fun isOutgoingTransaction(text: String): Boolean {
        val lowerText = text.lowercase()
        return lowerText.contains("debit") ||
                lowerText.contains("transfer keluar") ||
                lowerText.contains("uang keluar") ||
                lowerText.contains("pembayaran") ||
                lowerText.contains("pembelian") ||
                lowerText.contains("ditransfer ke")
    }

    fun isValidIncomingTransaction(text: String): Boolean =
        !isOutgoingTransaction(text) &&
                isIncomingTransaction(text) &&
                (parseAmount(text) ?: 0L) > 0L

    fun incomingParseFailureReason(text: String): String? {
        if (isOutgoingTransaction(text) || !isIncomingTransaction(text)) return null
        val amount = parseAmount(text)
        return if (amount == null || amount <= 0L) {
            "Nominal tidak terbaca."
        } else {
            null
        }
    }

}