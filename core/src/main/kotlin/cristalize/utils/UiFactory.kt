package cristalize.utils

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable

object UiFactory {

    /**
     * Создает пиксельную рамку в стиле Undertale (чёрный фон + цветной контур)
     * Возвращает Drawable и Texture (текстуру нужно очистить в dispose)
     */
    fun createPixelBox(
        borderColor: Color = Color.WHITE,
        fillColor: Color = Color.BLACK
    ): Pair<NinePatchDrawable, Texture> {
        val size = 9
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888).apply {
            // Заливаем внутренность
            setColor(fillColor)
            fill()

            // Рисуем внешнюю рамку толщиной 2 пикселя
            setColor(borderColor)
            drawRectangle(0, 0, size, size)
            drawRectangle(1, 1, size - 2, size - 2)
        }

        val texture = Texture(pixmap).apply {
            setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
        }
        pixmap.dispose()

        // Отступ 3 пикселя с каждой стороны, чтобы углы не растягивались
        val patch = NinePatch(texture, 3, 3, 3, 3)
        return Pair(NinePatchDrawable(patch), texture)
    }
}
