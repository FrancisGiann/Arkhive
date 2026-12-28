package tachiyomi.domain.chapter.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import tachiyomi.domain.chapter.model.Chapter

class ChapterSortTest {
    @Test
    fun `number sorting reads earliest first and keeps unknown chapters in source order`() {
        fun chapter(id: Long, number: Double, sourceOrder: Long) =
            Chapter.create().copy(id = id, chapterNumber = number, sourceOrder = sourceOrder)

        val chapters = listOf(
            chapter(1, 12.0, 0),
            chapter(2, -1.0, 1),
            chapter(3, 1.5, 2),
            chapter(4, 1.0, 3),
            chapter(5, Double.NaN, 4),
            chapter(6, 1.0, 5),
        )
        assertEquals(listOf(6L, 4L, 3L, 1L, 5L, 2L), chapters.sortedWith { a, b ->
            compareChapterNumbers(a, b, descending = false)
        }.map { it.id })
        assertEquals(listOf(1L, 3L, 4L, 6L, 2L, 5L), chapters.sortedWith { a, b ->
            compareChapterNumbers(a, b, descending = true)
        }.map { it.id })
    }
}
