package pe.reinodelmachetero.camfauna.data.local

import android.content.Context
import android.content.res.Configuration

class SettingsPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("camfauna_prefs", Context.MODE_PRIVATE)

    fun isDarkMode(): Boolean {
        if (!prefs.contains(KEY_DARK_MODE)) {
            val nightMask = prefsContextNightMode
            return nightMask
        }
        return prefs.getBoolean(KEY_DARK_MODE, false)
    }

    private val prefsContextNightMode: Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    companion object {
        private const val KEY_DARK_MODE = "camfauna_dark_mode"
    }
}
