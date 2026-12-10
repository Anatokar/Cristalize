package cristalize.world

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Rectangle
import cristalize.utils.GameConfig

class Player(
    x: Float,
    y: Float
) {
    private val size = 16f
    val bounds = Rectangle(x, y, size, size)

    var maxHp = 20
    var hp = 20

    val attackPatterns: MutableList<Array<IntArray>> = mutableListOf(
        // 1. Диагональный разрез (8x8)
        arrayOf(
            intArrayOf(1, 0, 0, 0, 0, 0, 0, 0),
            intArrayOf(0, 1, 0, 0, 0, 0, 0, 0),
            intArrayOf(0, 0, 1, 0, 0, 0, 0, 0),
            intArrayOf(0, 0, 0, 1, 0, 0, 0, 0),
            intArrayOf(0, 0, 0, 0, 1, 0, 0, 0),
            intArrayOf(0, 0, 0, 0, 0, 1, 0, 0),
            intArrayOf(0, 0, 0, 0, 0, 0, 1, 0),
            intArrayOf(0, 0, 0, 0, 0, 0, 0, 1)
        ),
        // 2. Крест (8x8)
        arrayOf(
            intArrayOf(0, 0, 0, 1, 1, 0, 0, 0),
            intArrayOf(0, 0, 0, 1, 1, 0, 0, 0),
            intArrayOf(0, 0, 0, 1, 1, 0, 0, 0),
            intArrayOf(1, 1, 1, 1, 1, 1, 1, 1),
            intArrayOf(1, 1, 1, 1, 1, 1, 1, 1),
            intArrayOf(0, 0, 0, 1, 1, 0, 0, 0),
            intArrayOf(0, 0, 0, 1, 1, 0, 0, 0),
            intArrayOf(0, 0, 0, 1, 1, 0, 0, 0)
        ),
        // 3. Ромб / Кристалл (8x8)
        arrayOf(
            intArrayOf(0, 0, 0, 1, 1, 0, 0, 0),
            intArrayOf(0, 0, 1, 0, 0, 1, 0, 0),
            intArrayOf(0, 1, 0, 0, 0, 0, 1, 0),
            intArrayOf(1, 0, 0, 0, 0, 0, 0, 1),
            intArrayOf(1, 0, 0, 0, 0, 0, 0, 1),
            intArrayOf(0, 1, 0, 0, 0, 0, 1, 0),
            intArrayOf(0, 0, 1, 0, 0, 1, 0, 0),
            intArrayOf(0, 0, 0, 1, 1, 0, 0, 0)
        )
    )

    fun update(delta: Float, dirX: Float, dirY: Float, walls: List<Wall>) {
        // 1. Движение и проверка коллизий по оси X
        val oldX = bounds.x
        bounds.x += dirX * GameConfig.PLAYER_SPEED * delta
        if (collidesWithWalls(walls)) {
            bounds.x = oldX
        }

        // 2. Движение и проверка коллизий по оси Y
        val oldY = bounds.y
        bounds.y += dirY * GameConfig.PLAYER_SPEED * delta
        if (collidesWithWalls(walls)) {
            bounds.y = oldY
        }
    }

    private fun collidesWithWalls(walls: List<Wall>): Boolean {
        for (wall in walls) {
            if (bounds.overlaps(wall.bounds)) {
                return true
            }
        }
        return false
    }

    fun render(batch: SpriteBatch, texture: Texture) {
        batch.draw(texture, bounds.x, bounds.y, bounds.width, bounds.height)
    }
}
