package mihon.readingapp.navigation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LibrarySearchPolicyTest {
    private fun decision(
        submitted: String? = "Title",
        current: String = "Title",
        ready: Boolean = true,
        hiddenVisit: Boolean = false,
        visible: Boolean = false,
        hidden: Boolean = false,
    ) = librarySearchDecision(submitted, current, ready, hiddenVisit, visible, hidden)

    @Test
    fun `typing and stale submissions never search sources`() {
        assertEquals(LibrarySearchDecision.IGNORE, decision(submitted = null))
        assertEquals(LibrarySearchDecision.IGNORE, decision(current = "New title"))
        assertEquals(LibrarySearchDecision.IGNORE, decision(submitted = ""))
    }

    @Test
    fun `wait for library and keep matching or hidden titles local`() {
        assertEquals(LibrarySearchDecision.WAIT, decision(ready = false))
        assertEquals(LibrarySearchDecision.LOCAL, decision(visible = true))
        assertEquals(LibrarySearchDecision.LOCAL, decision(hidden = true))
        assertEquals(LibrarySearchDecision.LOCAL, decision(hiddenVisit = true))
        assertEquals(LibrarySearchDecision.SOURCES, decision(current = "  Title  "))
    }
}
