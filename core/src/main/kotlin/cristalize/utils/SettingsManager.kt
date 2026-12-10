package cristalize.utils

import com.badlogic.gdx.Gdx

object SettingsManager {
    private const val PREFS_NAME = "cristalize_settings"

    var musicVolume: Float = 0.8f
        private set
    var sfxVolume: Float = 1.0f
        private set
    var vibrationEnabled: Boolean = true
        private set

    fun load() {
        val prefs = Gdx.app.getPreferences(PREFS_NAME)
        musicVolume = prefs.getFloat("music_vol", 0.8f)
        sfxVolume = prefs.getFloat("sfx_vol", 1.0f)
        vibrationEnabled = prefs.getBoolean("vibro", true)
    }

    fun setMusicVolume(volume: Float) {
        musicVolume = volume.coerceIn(0f, 1f)
        AudioManager.updateMusicVolume()
        save()
    }

    fun setSfxVolume(volume: Float) {
        sfxVolume = volume.coerceIn(0f, 1f)
        save()
    }

    fun toggleVibration() {
        vibrationEnabled = !vibrationEnabled
        if (vibrationEnabled) {
            vibrateSafe(40)
        }
        save()
    }

    fun vibrateSafe(milliseconds: Int) {
        if (!vibrationEnabled) return
        try {
            Gdx.input.vibrate(milliseconds)
        } catch (e: Exception) {
            // Игнорируем, если устройство не поддерживает вибрацию
        }
    }

    private fun save() {
        val prefs = Gdx.app.getPreferences(PREFS_NAME)
        prefs.putFloat("music_vol", musicVolume)
        prefs.putFloat("sfx_vol", sfxVolume)
        prefs.putBoolean("vibro", vibrationEnabled)
        prefs.flush()
    }
}
