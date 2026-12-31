package com.clearclause.app.data.preferences

import android.content.Context
import com.clearclause.app.core.constants.EngineConstants
import com.clearclause.app.domain.model.EngineConfig
import com.clearclause.app.domain.model.EngineMode
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnginePreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences(EngineConstants.PREFS_NAME, Context.MODE_PRIVATE)

    fun getConfig(): EngineConfig {
        val rawMode = prefs.getString(EngineConstants.KEY_ENGINE_MODE, EngineMode.DEMO_SIMULATOR.name)
        val mode = runCatching { EngineMode.valueOf(rawMode ?: EngineMode.DEMO_SIMULATOR.name) }
            .getOrDefault(EngineMode.DEMO_SIMULATOR)
        val modelId = prefs.getString(EngineConstants.KEY_MODEL_ID, EngineConstants.MODEL_FLASH_LITE)
            ?: EngineConstants.MODEL_FLASH_LITE
        val apiKey = prefs.getString(EngineConstants.KEY_API_KEY, "").orEmpty().trim()
        return EngineConfig(mode = mode, modelId = modelId, apiKey = apiKey)
    }

    fun saveConfig(config: EngineConfig) {
        prefs.edit()
            .putString(EngineConstants.KEY_ENGINE_MODE, config.mode.name)
            .putString(EngineConstants.KEY_MODEL_ID, config.modelId)
            .putString(EngineConstants.KEY_API_KEY, config.apiKey.trim())
            .apply()
    }
}
