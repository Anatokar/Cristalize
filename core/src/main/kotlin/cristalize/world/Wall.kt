package cristalize.world

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Rectangle
import cristalize.utils.GameConfig

class Wall(
    x: Float,
    y: Float,
    width: Float,
    height: Float
) {
    val bounds = Rectangle(x, y, width, height)

    fun render(batch: SpriteBatch, texture: Texture) {
        val tileSize = GameConfig.TILE_SIZE
        var drawX = bounds.x
        while (drawX < bounds.x + bounds.width) {
            var drawY = bounds.y
            while (drawY < bounds.y + bounds.height) {
                batch.draw(texture, drawX, drawY, tileSize, tileSize)
                drawY += tileSize
            }
            drawX += tileSize
        }
    }
}
