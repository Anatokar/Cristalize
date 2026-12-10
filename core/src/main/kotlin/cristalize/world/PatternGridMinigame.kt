package cristalize.world

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2

class PatternGridMinigame(
    private val targetPattern: Array<IntArray>,
    private val centerX: Float,
    private val centerY: Float,
    private val boxSize: Float = 64f, // 64 / 8 = ровно 8x8 пикселей на каждую клетку
    private val maxTime: Float = 4.0f
) {
    private val gridSize = 8
    private val cellSize = boxSize / gridSize
    private val startX = centerX - boxSize / 2f
    private val startY = centerY - boxSize / 2f

    private val drawnCells = Array(gridSize) { BooleanArray(gridSize) }

    private var timeLeft = maxTime
    private var hasStartedDrawing = false
    var isFinished = false
        private set

    fun update(delta: Float, isTouched: Boolean, touchWorldPos: Vector2) {
        if (isFinished) return

        timeLeft -= delta
        if (timeLeft <= 0f) {
            timeLeft = 0f
            isFinished = true
            return
        }

        if (isTouched) {
            val col = ((touchWorldPos.x - startX) / cellSize).toInt()
            val row = ((touchWorldPos.y - startY) / cellSize).toInt()

            if (col in 0 until gridSize && row in 0 until gridSize) {
                hasStartedDrawing = true
                val arrayRow = (gridSize - 1) - row
                drawnCells[arrayRow][col] = true
            }
        } else if (hasStartedDrawing) {
            isFinished = true
        }
    }

    fun calculateAccuracy(): Float {
        var totalTarget = 0
        var matched = 0
        var mistakes = 0

        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                val isTarget = targetPattern[r][c] == 1
                val isDrawn = drawnCells[r][c]

                if (isTarget) {
                    totalTarget++
                    if (isDrawn) matched++
                } else if (isDrawn) {
                    mistakes++
                }
            }
        }

        if (totalTarget == 0) return 0f
        // На сетке 8x8 палец чуть шире клетки, поэтому делаем мягкий штраф (0.25f) за случайное задевание соседней клетки
        val score = (matched - mistakes * 0.25f).coerceAtLeast(0f)
        return (score / totalTarget).coerceIn(0f, 1f)
    }

    fun render(shapeRenderer: ShapeRenderer) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)

        // 1. Чёрный фон окна сетки
        shapeRenderer.setColor(0.05f, 0.05f, 0.08f, 0.95f)
        shapeRenderer.rect(startX - 2f, startY - 2f, boxSize + 4f, boxSize + 4f)

        // 2. Отрисовка клеток 8x8 (отступ 0.5f, чтобы клетки не слипались на маленьком экране)
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                val drawX = startX + c * cellSize + 0.5f
                val drawY = startY + (gridSize - 1 - r) * cellSize + 0.5f
                val size = cellSize - 1f

                val isTarget = targetPattern[r][c] == 1
                val isDrawn = drawnCells[r][c]

                shapeRenderer.color = when {
                    isTarget && isDrawn -> Color(1f, 0.85f, 0.1f, 1f)   // Совпадение: жёлтый
                    !isTarget && isDrawn -> Color(0.9f, 0.25f, 0.25f, 1f) // Лишняя клетка: красный
                    isTarget -> Color(0.45f, 0.45f, 0.52f, 1f)            // Паттерн: серый
                    else -> Color(0.14f, 0.14f, 0.18f, 1f)                // Пустая клетка: тёмно-серый
                }
                shapeRenderer.rect(drawX, drawY, size, size)
            }
        }

        // 3. Полоска оставшегося времени сверху над сеткой
        val timeRatio = (timeLeft / maxTime).coerceIn(0f, 1f)
        shapeRenderer.setColor(0.2f, 0.85f, 1f, 1f)
        shapeRenderer.rect(startX, startY + boxSize + 4f, boxSize * timeRatio, 3f)

        shapeRenderer.end()

        // 4. Белая рамка вокруг сетки
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line)
        shapeRenderer.setColor(Color.WHITE)
        shapeRenderer.rect(startX - 2f, startY - 2f, boxSize + 4f, boxSize + 4f)
        shapeRenderer.end()
    }
}
