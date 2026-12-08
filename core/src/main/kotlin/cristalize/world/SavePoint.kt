package cristalize.world

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Rectangle

class SavePoint(
    val locationName: String,
    x: Float,
    y: Float,
    val description: String = "The glowing crystal fills you with determination."
) {
    val bounds = Rectangle(x, y, 16f, 16f)
    var cooldown = 0f

    fun update(delta: Float) {
        if (cooldown > 0f) cooldown -= delta
    }

    fun render(batch: SpriteBatch, texture: Texture) {
        batch.draw(texture, bounds.x, bounds.y, bounds.width, bounds.height)
    }
}
