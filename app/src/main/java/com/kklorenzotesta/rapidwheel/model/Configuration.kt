package com.kklorenzotesta.rapidwheel.model

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

@Serializable
data class Configuration(
    val actions: List<Action>,
)

object ConfigurationSerializer : Serializer<Configuration> {
    override val defaultValue: Configuration = Configuration(actions = emptyList())

    override suspend fun readFrom(input: InputStream): Configuration =
        try {
            Json.decodeFromString<Configuration>(
                input.readBytes().decodeToString(),
            )
        } catch (serialization: SerializationException) {
            throw CorruptionException("Unable to read Settings", serialization)
        }

    override suspend fun writeTo(
        t: Configuration,
        output: OutputStream,
    ) {
        withContext(Dispatchers.IO) {
            output.write(
                Json
                    .encodeToString(t)
                    .encodeToByteArray(),
            )
        }
    }
}
