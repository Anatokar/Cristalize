package cristalize.utils

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture

object Assets {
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

    fun load() {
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
    }

    private fun loadPixelTexture(path: String): Texture {
        return Texture(Gdx.files.internal(path)).apply {
            // Nearest сохраняет четкие квадратные пиксели без размытия
            setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
        }
    }

    fun dispose() {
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
    }
}
