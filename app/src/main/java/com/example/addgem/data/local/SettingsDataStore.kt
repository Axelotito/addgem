package com.example.addgem.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.addgem.domain.model.AppSettings
import com.example.addgem.domain.model.QuickAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "addgem_settings")

class SettingsDataStore(
    private val context: Context,
    private val json: Json
) {
    private object Keys {
        val API_KEY = stringPreferencesKey("api_key")
        val MODEL_NAME = stringPreferencesKey("model_name")
        val QUICK_ACTIONS = stringPreferencesKey("quick_actions")
    }

    val defaultActions = listOf(
        QuickAction(
            id = "fix_grammar",
            title = "Corregir",
            prompt = "Corrige la ortografía, puntuación y gramática manteniendo el tono original."
        ),
        QuickAction(
            id = "translate",
            title = "Traducir",
            prompt = "Si el texto está en español, tradúcelo al inglés natural. Si está en otro idioma, tradúcelo al español."
        ),
        QuickAction(
            id = "formalize",
            title = "Formalizar",
            prompt = "Reescribe el texto con un tono profesional, claro y respetuoso."
        )
    )

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val actionsJson = prefs[Keys.QUICK_ACTIONS]
        val actions = if (actionsJson.isNullOrBlank()) {
            defaultActions
        } else {
            runCatching { json.decodeFromString<List<QuickAction>>(actionsJson) }
                .getOrDefault(defaultActions)
        }

        AppSettings(
            apiKey = prefs[Keys.API_KEY].orEmpty(),
            modelName = prefs[Keys.MODEL_NAME].takeUnless { it.isNullOrBlank() } ?: "gemini-2.5-flash",
            quickActions = actions
        )
    }

    suspend fun saveApiKey(apiKey: String) {
        context.dataStore.edit { it[Keys.API_KEY] = apiKey.trim() }
    }

    suspend fun saveModelName(modelName: String) {
        context.dataStore.edit { it[Keys.MODEL_NAME] = modelName.trim() }
    }

    suspend fun saveActions(actions: List<QuickAction>) {
        context.dataStore.edit { it[Keys.QUICK_ACTIONS] = json.encodeToString(actions) }
    }

    suspend fun saveQuickActions(actions: List<QuickAction>) {
        context.dataStore.edit { it[Keys.QUICK_ACTIONS] = json.encodeToString(actions) }
    }
}
