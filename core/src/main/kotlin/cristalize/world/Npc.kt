package cristalize.world

import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle

class Npc(
    val name: String,
    x: Float,
    y: Float,
    val greeting: String,
    val talkResponse: String
) {
    private val size = 14f
    val bounds = Rectangle(x, y, size, size)
    var talkCooldown = 0f

    fun update(delta: Float) {
        if (talkCooldown > 0f) {
            talkCooldown -= delta
        }
    }

    fun render(shapeRenderer: ShapeRenderer) {
        shapeRenderer.rect(bounds.x, bounds.y, bounds.width, bounds.height)
    }
}
