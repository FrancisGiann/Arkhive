package eu.kanade.presentation.browse

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import tachiyomi.domain.source.model.Source

class SourceSearchTest {
    private fun source(id: Long, name: String, lang: String) = Source(
        id = id,
        name = name,
        lang = lang,
        supportsLatest = false,
        isStub = false,
    )

    @Test
    fun searchKeepsOnlyMatchingItemsAndTheirHeaders() {
        val first = SourceUiModel.Item(source(1, "Example Manga", "en"))
        val second = SourceUiModel.Item(source(2, "Other", "ja"))
        val third = SourceUiModel.Item(source(3, "Example Comics", "fr"))
        val items = listOf(
            SourceUiModel.Header("en"), first,
            SourceUiModel.Header("ja"), second,
            SourceUiModel.Header("fr"), third,
        )

        assertEquals(
            listOf(SourceUiModel.Header("en"), first, SourceUiModel.Header("fr"), third),
            items.filterSources("  EXAMPLE  "),
        )
        assertEquals(listOf(SourceUiModel.Header("ja"), second), items.filterSources("2"))
        assertEquals(listOf(SourceUiModel.Header("fr"), third), items.filterSources("(FR)"))
        assertEquals(emptyList<SourceUiModel>(), items.filterSources("missing"))
        assertEquals(items, items.filterSources("   "))
    }
}
