package cristalize.utils

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture

object Assets {
    lateinit var playerTex: Texture
    lateinit var enemyTex: Texture
    lateinit var npcTex: Texture
    lateinit var wallTex: Texture
    lateinit var floorTex: Texture

    fun load() {
        playerTex = loadPixelTexture("player.png")
        enemyTex = loadPixelTexture("enemy.png")
        npcTex = loadPixelTexture("npc.png")
        wallTex = loadPixelTexture("wall.png")
        floorTex = loadPixelTexture("floor.png")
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
    }
}
