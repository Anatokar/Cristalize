package cristalize.world

import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle

class Wall(
    x: Float,
    y: Float,
    width: Float,
    height: Float
) {
    val bounds = Rectangle(x, y, width, height)

    fun render(shapeRenderer: ShapeRenderer) {
        shapeRenderer.rect(bounds.x, bounds.y, bounds.width, bounds.height)
    }
}
