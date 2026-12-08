package cristalize.utils

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture

object Assets {
    lateinit var menuBgTex: Texture
    lateinit var btnNewGameTex: Texture
    lateinit var btnNewGameDownTex: Texture
    lateinit var btnLoadTex: Texture
    lateinit var btnLoadDownTex: Texture
    lateinit var btnSettingsTex: Texture
    lateinit var btnSettingsDownTex: Texture
    lateinit var btnExitTex: Texture
    lateinit var btnExitDownTex: Texture
    lateinit var playerTex: Texture
    lateinit var enemyTex: Texture
    lateinit var npcTex: Texture
    lateinit var wallTex: Texture
    lateinit var floorTex: Texture

    lateinit var dialogBoxTex: Texture
    lateinit var btnTalkTex: Texture
    lateinit var btnTalkDownTex: Texture
    lateinit var btnLeaveTex: Texture
    lateinit var btnLeaveDownTex: Texture

    lateinit var btnFightTex: Texture
    lateinit var btnFightDownTex: Texture
    lateinit var btnMercyTex: Texture
    lateinit var btnMercyDownTex: Texture

    lateinit var btnPauseTex: Texture
    lateinit var btnPauseDownTex: Texture
    lateinit var btnResumeTex: Texture
    lateinit var btnResumeDownTex: Texture
    lateinit var btnMenuTex: Texture
    lateinit var btnMenuDownTex: Texture

    lateinit var savePointTex: Texture
    lateinit var btnSaveTex: Texture
    lateinit var btnSaveDownTex: Texture

    fun load() {
        menuBgTex = loadPixelTexture("menu_bg.png")
        btnNewGameTex = loadPixelTexture("btn_new_game.png")
        btnNewGameDownTex = loadPixelTexture("btn_new_game_down.png")
        btnLoadTex = loadPixelTexture("btn_load.png")
        btnLoadDownTex = loadPixelTexture("btn_load_down.png")
        btnSettingsTex = loadPixelTexture("btn_settings.png")
        btnSettingsDownTex = loadPixelTexture("btn_settings_down.png")
        btnExitTex = loadPixelTexture("btn_exit.png")
        btnExitDownTex = loadPixelTexture("btn_exit_down.png")

        playerTex = loadPixelTexture("player.png")
        enemyTex = loadPixelTexture("enemy.png")
        npcTex = loadPixelTexture("npc.png")
        wallTex = loadPixelTexture("wall.png")
        floorTex = loadPixelTexture("floor.png")

        dialogBoxTex = loadPixelTexture("dialog_box.png")
        btnTalkTex = loadPixelTexture("btn_talk.png")
        btnTalkDownTex = loadPixelTexture("btn_talk_down.png")
        btnLeaveTex = loadPixelTexture("btn_leave.png")
        btnLeaveDownTex = loadPixelTexture("btn_leave_down.png")

        btnFightTex = loadPixelTexture("btn_fight.png")
        btnFightDownTex = loadPixelTexture("btn_fight_down.png")
        btnMercyTex = loadPixelTexture("btn_mercy.png")
        btnMercyDownTex = loadPixelTexture("btn_mercy_down.png")

        btnPauseTex = loadPixelTexture("btn_pause.png")
        btnPauseDownTex = loadPixelTexture("btn_pause_down.png")
        btnResumeTex = loadPixelTexture("btn_resume.png")
        btnResumeDownTex = loadPixelTexture("btn_resume_down.png")
        btnMenuTex = loadPixelTexture("btn_menu.png")
        btnMenuDownTex = loadPixelTexture("btn_menu_down.png")

        savePointTex = loadPixelTexture("save_point.png")
        btnSaveTex = loadPixelTexture("btn_save.png")
        btnSaveDownTex = loadPixelTexture("btn_save_down.png")
    }

    private fun loadPixelTexture(path: String): Texture {
        return Texture(Gdx.files.internal(path)).apply {
            // Nearest сохраняет четкие квадратные пиксели без размытия
            setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
        }
    }

    fun dispose() {
        menuBgTex.dispose()
        btnNewGameTex.dispose()
        btnNewGameDownTex.dispose()
        btnLoadTex.dispose()
        btnLoadDownTex.dispose()
        btnSettingsTex.dispose()
        btnSettingsDownTex.dispose()
        btnExitTex.dispose()
        btnExitDownTex.dispose()

        playerTex.dispose()
        enemyTex.dispose()
        npcTex.dispose()
        wallTex.dispose()
        floorTex.dispose()

        dialogBoxTex.dispose()
        btnTalkTex.dispose()
        btnTalkDownTex.dispose()
        btnLeaveTex.dispose()
        btnLeaveDownTex.dispose()

        btnFightTex.dispose()
        btnFightDownTex.dispose()
        btnMercyTex.dispose()
        btnMercyDownTex.dispose()

        btnPauseTex.dispose()
        btnPauseDownTex.dispose()
        btnResumeTex.dispose()
        btnResumeDownTex.dispose()
        btnMenuTex.dispose()
        btnMenuDownTex.dispose()

        savePointTex.dispose()
        btnSaveTex.dispose()
        btnSaveDownTex.dispose()
    }
}
