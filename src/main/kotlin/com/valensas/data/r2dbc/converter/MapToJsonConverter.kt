package com.valensas.data.r2dbc.converter

import io.r2dbc.postgresql.codec.Json
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.GenericConverter
import org.springframework.data.convert.WritingConverter
import tools.jackson.databind.ObjectMapper

/**
 * Writes a [Map] into a jsonb column. Declared as a [GenericConverter] with a raw [Map] convertible
 * pair (rather than `Converter<Map<Any, Any?>, Json>`) so the Boot 4 AOT processor does not walk the
 * parameterized `Map<Object, Object>` source type into Jackson's serialization internals.
 */
@WritingConverter
class MapToJsonConverter(
    private val objectMapper: ObjectMapper
) : GenericConverter {
    override fun getConvertibleTypes(): Set<GenericConverter.ConvertiblePair> =
        setOf(GenericConverter.ConvertiblePair(Map::class.java, Json::class.java))

    override fun convert(
        source: Any?,
        sourceType: TypeDescriptor,
        targetType: TypeDescriptor
    ): Any? = source?.let { Json.of(objectMapper.writeValueAsString(it)) }
}