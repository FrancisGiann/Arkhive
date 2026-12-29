package mihon.readingapp.navigation

internal enum class LibrarySearchDecision { IGNORE, WAIT, LOCAL, SOURCES }

/** Only an explicit, current submission may leave the local library. */
internal fun librarySearchDecision(
    submitted: String?,
    current: String,
    ready: Boolean,
    hiddenVisit: Boolean,
    visibleMatch: Boolean,
    hiddenMatch: Boolean,
): LibrarySearchDecision {
    if (submitted.isNullOrBlank() || submitted != current.trim()) return LibrarySearchDecision.IGNORE
    if (!ready) return LibrarySearchDecision.WAIT
    if (hiddenVisit || visibleMatch || hiddenMatch) return LibrarySearchDecision.LOCAL
    return LibrarySearchDecision.SOURCES
}
