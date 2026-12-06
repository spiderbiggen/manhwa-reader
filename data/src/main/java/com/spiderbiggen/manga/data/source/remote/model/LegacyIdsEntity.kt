package com.spiderbiggen.manga.data.source.remote.model

import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class LegacyIdsEntity(
    /** The series of every manga id. */
    val mangas: Map<LegacyMangaId, SeriesId>,
    val chapters: List<LegacyChapterEntity>,
)

/** A chapter id of API v1 with the series and chapter number it belongs to. */
@Serializable(with = LegacyChapterSerializer::class)
data class LegacyChapterEntity(
    val id: ChapterId,
    val seriesId: SeriesId,
    val index: UInt,
    val subIndex: UInt?,
)

/** The server sends these as `[chapter_id, series_id, index, sub_index]` to keep the list small. */
object LegacyChapterSerializer : KSerializer<LegacyChapterEntity> {
    private val delegate = ListSerializer(JsonElement.serializer())

    override val descriptor: SerialDescriptor = delegate.descriptor

    override fun deserialize(decoder: Decoder): LegacyChapterEntity {
        val values = delegate.deserialize(decoder)
        if (values.size != 4) {
            throw SerializationException("Expected 4 values for a chapter, got ${values.size}")
        }
        val (id, seriesId, index, subIndex) = values
        return LegacyChapterEntity(
            id = ChapterId(id.jsonPrimitive.content),
            seriesId = SeriesId(seriesId.jsonPrimitive.content),
            index = index.jsonPrimitive.content.toUInt(),
            subIndex = if (subIndex is JsonNull) null else subIndex.jsonPrimitive.content.toUInt(),
        )
    }

    override fun serialize(encoder: Encoder, value: LegacyChapterEntity) {
        delegate.serialize(
            encoder,
            listOf(
                JsonPrimitive(value.id.value),
                JsonPrimitive(value.seriesId.value),
                JsonPrimitive(value.index.toLong()),
                value.subIndex?.let { JsonPrimitive(it.toLong()) } ?: JsonNull,
            ),
        )
    }
}
