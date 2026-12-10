package cristalize.world

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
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
    private val size = 16f
    val bounds = Rectangle(x, y, size, size)

    fun render(batch: SpriteBatch, texture: Texture) {
        batch.draw(texture, bounds.x, bounds.y, bounds.width, bounds.height)
    }
}
