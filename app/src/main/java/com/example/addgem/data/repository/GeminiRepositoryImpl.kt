package com.example.addgem.data.repository

import com.example.addgem.data.remote.GeminiApiService
import com.example.addgem.data.remote.dto.Content
import com.example.addgem.data.remote.dto.GeminiRequest
import com.example.addgem.data.remote.dto.GenerationConfig
import com.example.addgem.data.remote.dto.Part
import com.example.addgem.data.remote.dto.StructuredOptionsResponse
import com.example.addgem.domain.model.ProcessResult
import com.example.addgem.domain.repository.GeminiRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.SocketTimeoutException

class GeminiRepositoryImpl(
    private val apiService: GeminiApiService,
    private val json: Json
) : GeminiRepository {

    override suspend fun generateVariants(
        apiKey: String,
        model: String,
        actionPrompt: String,
        originalText: String
    ): ProcessResult = withContext(Dispatchers.IO) {
        val systemPrompt = """
            Eres un asistente de escritura integrado en Android.
            Aplica la instrucción al texto proporcionado y devuelve EXACTAMENTE 3 variantes distintas listas para usar.
            No incluyas explicaciones ni prefijos como "Opción 1:".
            Instrucción: $actionPrompt
        """.trimIndent()

        val request = GeminiRequest(
            systemInstruction = Content(parts = listOf(Part(systemPrompt))),
            contents = listOf(
                Content(
                    role = "user",
                    parts = listOf(Part(originalText))
                )
            ),
            generationConfig = GenerationConfig()
        )

        try {
            val response = apiService.generateContent(
                model = model.trim(),
                apiKey = apiKey.trim(),
                request = request
            )

            if (response.isSuccessful) {
                val rawJsonText = response.body()
                    ?.candidates
                    ?.firstOrNull()
                    ?.content
                    ?.parts
                    ?.firstOrNull()
                    ?.text
                    ?: return@withContext ProcessResult.Error("Gemini devolvió una respuesta vacía.")

                val parsed = json.decodeFromString<StructuredOptionsResponse>(rawJsonText)
                val validOptions = parsed.options
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .take(3)

                if (validOptions.isEmpty()) {
                    ProcessResult.Error("No se pudieron generar variantes válidas.")
                } else {
                    ProcessResult.Success(validOptions)
                }
            } else {
                ProcessResult.Error(mapHttpError(response.code()))
            }
        } catch (e: SocketTimeoutException) {
            ProcessResult.Error("Tiempo de espera agotado. Revisa tu conexión e intenta de nuevo.")
        } catch (e: IOException) {
            ProcessResult.Error("Sin conexión a internet o fallo de red.")
        } catch (e: Exception) {
            ProcessResult.Error("Error inesperado: ${e.localizedMessage ?: "desconocido"}")
        }
    }

    private fun mapHttpError(code: Int): String = when (code) {
        400, 403 -> "API Key inválida o sin permisos. Revísala en Ajustes."
        404 -> "Modelo no encontrado. Actualiza el nombre del modelo en Ajustes."
        429 -> "Límite de cuota alcanzado. Intenta más tarde."
        in 500..599 -> "Error temporal en los servidores de Gemini ($code)."
        else -> "Error HTTP $code al comunicarse con Gemini."
    }
}