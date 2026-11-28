package dev.hamza.quran

import java.text.Normalizer

data class Chapter(val id: Int, val arabic: String, val latin: String, val verses: List<String>) {
    fun matches(query: String): Boolean {
        val term = searchKey(query)
        return term.isEmpty() || term == id.toString() ||
            searchKey(arabic).contains(term) || searchKey(latin).contains(term)
    }
}

private val marks = Regex("[\\p{M}\\s'’\\-ـ]")
private fun searchKey(text: String): String =
    Normalizer.normalize(text.trim().lowercase(), Normalizer.Form.NFD)
        .replace(marks, "").replace('ٱ', 'ا')
        .map { if (it.isDigit()) it.digitToInt().digitToChar() else it }.joinToString("")
