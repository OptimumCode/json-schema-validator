package io.github.optimumcode.json.schema

import io.github.optimumcode.json.schema.internal.wellknown.Draft7
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.core.spec.style.FunSpec
import kotlinx.serialization.ExperimentalSerializationApi

@OptIn(ExperimentalSerializationApi::class)
@Suppress("unused")
class JsonSchemaStreamTest : FunSpec() {
  init {
    test("definition is loaded from input stream") {
      Draft7.SCHEMA.content.byteInputStream().use { stream ->
        shouldNotThrowAny {
          JsonSchema.fromStream(stream)
        }
      }
    }
  }
}