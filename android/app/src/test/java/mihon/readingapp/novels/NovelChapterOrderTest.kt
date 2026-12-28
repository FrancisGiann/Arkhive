package mihon.readingapp.novels

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NovelChapterOrderTest {
    @Test
    fun `numbered chapters are sorted while unnamed source positions and ties stay stable`() {
        fun chapter(id: String, number: Double?) =
            ChapterState(id = id, novelId = "novel", path = id, name = id, position = 0, chapterNumber = number)

        val chapters = listOf(
            chapter("third", 3.0), chapter("prologue", null), chapter("second", 2.0),
            chapter("first-a", 1.0), chapter("special", Double.NaN), chapter("first-b", 1.0),
        )
        assertEquals(
            listOf("first-a", "prologue", "first-b", "second", "special", "third"),
            chapters.inReadingOrder().map { it.id },
        )
    }

    @Test
    fun `unnumbered source order is unchanged`() {
        val chapters = listOf("b", "a").map {
            ChapterState(id = it, novelId = "novel", path = it, name = it, position = 0)
        }
        assertEquals(chapters, chapters.inReadingOrder())
    }
}
