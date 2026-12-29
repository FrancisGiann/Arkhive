package mihon.readingapp.novels

/** Sort known chapter numbers while retaining the source positions of unnumbered chapters. */
internal fun List<ChapterState>.inReadingOrder(): List<ChapterState> = inReadingOrder { it.chapterNumber }

internal fun <T> List<T>.inReadingOrder(numberOf: (T) -> Double?): List<T> {
    fun T.numberOrNull() = numberOf(this)?.takeIf { it.isFinite() && it >= 0 }

    val numbered = filter { it.numberOrNull() != null }.sortedBy { it.numberOrNull() }
    if (numbered.size < 2) return this
    var index = 0
    return map { chapter ->
        if (chapter.numberOrNull() == null) chapter else numbered[index++]
    }
}
