package com.shimu.ai.data

import android.content.Context

class SettingsStore(ctx: Context) {
    private val p = ctx.getSharedPreferences("shimu_settings", Context.MODE_PRIVATE)

    var apiKey: String
        get() = p.getString("api_key", "") ?: ""
        set(v) { p.edit().putString("api_key", v.trim()).apply() }

    var model: String
        get() = p.getString("model", DEFAULT_MODEL) ?: DEFAULT_MODEL
        set(v) { p.edit().putString("model", v.trim()).apply() }

    companion object {
        const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
    }
}
