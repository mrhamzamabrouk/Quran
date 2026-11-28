package dev.hamza.quran

import org.junit.Assert.*
import org.junit.Test

class ChapterTest {
    private val opening = Chapter(1, "الفاتحة", "Al-Fatihah", emptyList())
    @Test fun searchesBothNames() {
        assertTrue(opening.matches("al fatih"))
        assertTrue(opening.matches("الْفَاتِحَة"))
    }
    @Test fun acceptsWesternAndArabicNumbers() {
        assertTrue(opening.matches("1"))
        assertTrue(opening.matches("١"))
        assertFalse(opening.matches("11"))
    }
    @Test fun emptyQueryShowsAll() {
        assertTrue(opening.matches(" "))
        assertFalse(opening.matches("kawthar"))
    }
}
