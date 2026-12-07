package com.example.addgem.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeminiRequest(
    @SerialName("system_instruction")
    val systemInstruction: Content,
    val contents: List<Content>,
    val generationConfig: GenerationConfig
)

@Serializable
data class Content(
    val role: String? = null,
    val parts: List<Part>
)

@Serializable
data class Part(
    val text: String
)

@Serializable
data class GenerationConfig(
    val responseMimeType: String = "application/json",
    val responseSchema: ResponseSchema = ResponseSchema.threeOptionsSchema()
)

@Serializable
data class ResponseSchema(
    val type: String,
    val properties: Map<String, SchemaProperty>,
    val required: List<String>
) {
    companion object {
        fun threeOptionsSchema() = ResponseSchema(
            type = "OBJECT",
            properties = mapOf(
                "options" to SchemaProperty(
                    type = "ARRAY",
                    description = "Exactamente 3 variantes distintas del texto procesado.",
                    items = SchemaItem(type = "STRING"),
                    minItems = 3,
                    maxItems = 3
                )
            ),
            required = listOf("options")
        )
    }
}

@Serializable
data class SchemaProperty(
    val type: String,
    val description: String? = null,
    val items: SchemaItem? = null,
    val minItems: Int? = null,
    val maxItems: Int? = null
)

@Serializable
data class SchemaItem(
    val type: String
)

@Serializable
data class GeminiResponse(
    val candidates: List<Candidate> = emptyList()
)

@Serializable
data class Candidate(
    val content: Content? = null
)

@Serializable
data class StructuredOptionsResponse(
    val options: List<String> = emptyList()
)