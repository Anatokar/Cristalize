package cristalize.world

import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle

class Enemy(
    val name: String,
    x: Float,
    y: Float,
    var hp: Int = 30,
    val maxHp: Int = 30,
    val attack: Int = 5
) {
    private val size = 14f
    val bounds = Rectangle(x, y, size, size)

    fun render(shapeRenderer: ShapeRenderer) {
        shapeRenderer.rect(bounds.x, bounds.y, bounds.width, bounds.height)
    }
}
