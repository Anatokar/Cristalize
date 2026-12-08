package cristalize.world

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Rectangle
import cristalize.utils.Assets

class Npc(
    val name: String,
    x: Float,
    y: Float,
    val greeting: String,
    val talkResponse: String,
    val portrait: Texture? = null
) {
    private val size = 14f
    val bounds = Rectangle(x, y, size, size)
    var talkCooldown = 0f

    fun update(delta: Float) {
        if (talkCooldown > 0f) {
            talkCooldown -= delta
        }
    }

    fun render(batch: SpriteBatch, texture: Texture) {
        batch.draw(texture, bounds.x, bounds.y, bounds.width, bounds.height)
    }
}
