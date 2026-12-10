package cristalize.utils

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Music
import com.badlogic.gdx.audio.Sound

object AudioManager {
    // Фоновая музыка для разных состояний игры
    private var menuMusic: Music? = null
    private var worldMusic: Music? = null
    private var battleMusic: Music? = null
    private var currentMusic: Music? = null

    // Короткие звуковые эффекты
    private var clickSfx: Sound? = null
    private var hitSfx: Sound? = null
    private var hurtSfx: Sound? = null
    private var saveSfx: Sound? = null
    private var textSfx: Sound? = null

    fun load() {
        menuMusic = loadMusic("audio/menu.ogg")
        worldMusic = loadMusic("audio/world.ogg")
        battleMusic = loadMusic("audio/battle.ogg")

        clickSfx = loadSound("audio/click.wav")
        hitSfx = loadSound("audio/hit.wav")
        hurtSfx = loadSound("audio/hurt.wav")
        saveSfx = loadSound("audio/save.wav")
        textSfx = loadSound("audio/text.wav")
    }

    private fun loadMusic(path: String): Music? {
        val file = Gdx.files.internal(path)
        return if (file.exists()) {
            Gdx.audio.newMusic(file).apply { isLooping = true }
        } else null
    }

    private fun loadSound(path: String): Sound? {
        val file = Gdx.files.internal(path)
        return if (file.exists()) Gdx.audio.newSound(file) else null
    }

    // --- Управление фоновой музыкой ---

    fun playMenuMusic() = switchMusic(menuMusic)
    fun playWorldMusic() = switchMusic(worldMusic)
    fun playBattleMusic() = switchMusic(battleMusic)

    fun stopMusic() {
        currentMusic?.stop()
        currentMusic = null
    }

    fun updateMusicVolume() {
        currentMusic?.volume = SettingsManager.musicVolume
    }

    private fun switchMusic(target: Music?) {
        if (currentMusic == target) {
            updateMusicVolume()
            if (target != null && !target.isPlaying) target.play()
            return
        }
        currentMusic?.stop()
        currentMusic = target
        currentMusic?.apply {
            volume = SettingsManager.musicVolume
            play()
        }
    }

    // --- Проигрывание звуковых эффектов ---

    fun playClick() = playSfx(clickSfx)
    fun playHit() = playSfx(hitSfx)
    fun playHurt() = playSfx(hurtSfx)
    fun playSave() = playSfx(saveSfx)
    fun playTextBlip() = playSfx(textSfx, volumeScale = 0.5f)

    private fun playSfx(sound: Sound?, volumeScale: Float = 1f) {
        val vol = SettingsManager.sfxVolume * volumeScale
        if (vol > 0f) {
            sound?.play(vol)
        }
    }

    fun dispose() {
        menuMusic?.dispose()
        worldMusic?.dispose()
        battleMusic?.dispose()
        clickSfx?.dispose()
        hitSfx?.dispose()
        hurtSfx?.dispose()
        saveSfx?.dispose()
        textSfx?.dispose()
    }
}
