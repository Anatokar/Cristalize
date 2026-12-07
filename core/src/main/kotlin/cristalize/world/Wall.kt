package cristalize.world

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Rectangle

class Wall(
    x: Float,
    y: Float,
    width: Float,
    height: Float
) {
    val bounds = Rectangle(x, y, width, height)

    fun render(batch: SpriteBatch, texture: Texture) {
        batch.draw(texture, bounds.x, bounds.y, bounds.width, bounds.height)
    }
}
