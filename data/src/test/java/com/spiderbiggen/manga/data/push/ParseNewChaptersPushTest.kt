package com.spiderbiggen.manga.data.push

import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.push.NewChaptersPush
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ParseNewChaptersPushTest {
    private val data =
        mapOf(
            "type" to "new_chapters",
            "series_count" to "2",
            "title" to "Solo Leveling",
            "series_ids" to """["0198a1","0198b2"]""",
        )

    @Test
    fun `given a new chapters message when parsed then its values are read in order`() {
        assertEquals(
            NewChaptersPush(2, "Solo Leveling", listOf(SeriesId("0198a1"), SeriesId("0198b2"))),
            parseNewChaptersPush(data),
        )
    }

    @Test
    fun `given more series than ids when parsed then the count is kept`() {
        assertEquals(80, parseNewChaptersPush(data + ("series_count" to "80"))?.seriesCount)
    }

    @Test
    fun `given no ids when parsed then the message is still usable`() {
        assertEquals(
            emptyList<SeriesId>(),
            parseNewChaptersPush(data + ("series_ids" to "[]"))?.seriesIds,
        )
    }

    @Test
    fun `given another type when parsed then it is ignored`() {
        assertNull(parseNewChaptersPush(data + ("type" to "announcement")))
    }

    @Test
    fun `given a missing value when parsed then it is ignored`() {
        data.keys.forEach { key -> assertNull(key, parseNewChaptersPush(data - key)) }
    }

    @Test
    fun `given an unusable value when parsed then it is ignored`() {
        listOf(
                "series_count" to "0",
                "series_count" to "many",
                "title" to " ",
                "series_ids" to "0198a1",
                "series_ids" to """{"id":"0198a1"}""",
                "series_ids" to "[",
            )
            .forEach { broken ->
                assertNull(broken.toString(), parseNewChaptersPush(data + broken))
            }
    }
}
