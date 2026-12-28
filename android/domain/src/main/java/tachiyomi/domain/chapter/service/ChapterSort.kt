package tachiyomi.domain.chapter.service

import tachiyomi.core.common.util.lang.compareToWithCollator
import tachiyomi.domain.chapter.model.Chapter
import tachiyomi.domain.manga.model.Manga

fun getChapterSort(
    manga: Manga,
    sortDescending: Boolean = manga.sortDescending(),
): (
    Chapter,
    Chapter,
) -> Int {
    return when (manga.sorting) {
        Manga.CHAPTER_SORTING_SOURCE -> when (sortDescending) {
            true -> { c1, c2 -> c1.sourceOrder.compareTo(c2.sourceOrder) }
            false -> { c1, c2 -> c2.sourceOrder.compareTo(c1.sourceOrder) }
        }
        Manga.CHAPTER_SORTING_NUMBER -> { c1, c2 ->
            compareChapterNumbers(c1, c2, sortDescending)
        }
        Manga.CHAPTER_SORTING_UPLOAD_DATE -> when (sortDescending) {
            true -> { c1, c2 -> compareValues(c2.dateUpload, c1.dateUpload) }
            false -> { c1, c2 -> compareValues(c1.dateUpload, c2.dateUpload) }
        }
        Manga.CHAPTER_SORTING_ALPHABET -> when (sortDescending) {
            true -> { c1, c2 -> c2.name.compareToWithCollator(c1.name) }
            false -> { c1, c2 -> c1.name.compareToWithCollator(c2.name) }
        }
        else -> throw NotImplementedError("Invalid chapter sorting method: ${manga.sorting}")
    }
}

/** Unnumbered chapters follow numbered ones in source order, in either direction. */
internal fun compareChapterNumbers(c1: Chapter, c2: Chapter, descending: Boolean): Int {
    val first = c1.chapterNumber.takeIf { it.isFinite() && it >= 0 }
    val second = c2.chapterNumber.takeIf { it.isFinite() && it >= 0 }
    if (first == null && second != null) return 1
    if (first != null && second == null) return -1
    if (first != null && second != null) {
        val numberOrder = if (descending) second.compareTo(first) else first.compareTo(second)
        if (numberOrder != 0) return numberOrder
    }
    // Source order is newest-first, with the newest chapter at index zero.
    val sourceOrder = if (descending) c1.sourceOrder.compareTo(c2.sourceOrder)
    else c2.sourceOrder.compareTo(c1.sourceOrder)
    return if (sourceOrder != 0) sourceOrder else c1.id.compareTo(c2.id)
}
