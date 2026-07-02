package com.valensas.data.r2dbc.converter

import io.r2dbc.postgresql.codec.Json
import org.springframework.core.convert.TypeDescriptor
import org.springframework.core.convert.converter.GenericConverter
import org.springframework.data.convert.ReadingConverter
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper

/**
 * Reads a jsonb column into a [Map]. Declared as a [GenericConverter] with a raw [Map] convertible
 * pair (rather than `Converter<Json, Map<Any, Any?>>`) so the Boot 4 AOT processor does not walk the
 * parameterized `Map<Object, Object>` target type into Jackson's deserialization internals.
 */
@ReadingConverter
class JsonToMapConverter(
    private val objectMapper: ObjectMapper
) : GenericConverter {
    override fun getConvertibleTypes(): Set<GenericConverter.ConvertiblePair> =
        setOf(GenericConverter.ConvertiblePair(Json::class.java, Map::class.java))

    override fun convert(
        source: Any?,
        sourceType: TypeDescriptor,
        targetType: TypeDescriptor
    ): Any? {
        source as Json
        val typeRef: TypeReference<Map<Any, Any?>> = object : TypeReference<Map<Any, Any?>>() {}
        return objectMapper.readValue(source.asArray(), typeRef)
    }
}