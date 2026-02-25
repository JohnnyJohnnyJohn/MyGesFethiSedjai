package com.example.mygesfethisedjai.remote

import com.squareup.moshi.JsonQualifier
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import java.lang.reflect.Type

@Retention(AnnotationRetention.RUNTIME)
@JsonQualifier
annotation class DoubleOrStringAsString

/**
 * Moshi adapter: JSON value can be a number (e.g. 1.0) or a string (e.g. "N.C.").
 * Parses to [String] for use in DTOs.
 */
class DoubleOrStringAsStringAdapter : com.squareup.moshi.JsonAdapter<String>() {
    override fun fromJson(reader: JsonReader): String? {
        return when (reader.peek()) {
            JsonReader.Token.NUMBER -> reader.nextDouble().toString()
            JsonReader.Token.STRING -> reader.nextString()
            JsonReader.Token.NULL -> reader.nextNull<String>()
            else -> {
                reader.skipValue()
                null
            }
        }
    }

    override fun toJson(writer: JsonWriter, value: String?) {
        value?.let { writer.value(it) } ?: writer.nullValue()
    }
}
