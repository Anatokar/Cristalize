package cristalize.utils

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.ui.Touchpad
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable

object JoystickFactory {

    fun createTouchpad(deadzoneRadius: Float = 5f): Pair<Touchpad, List<Texture>> {
        val bgTexture = createCircleTexture(48, Color(1f, 1f, 1f, 0.25f))
        val knobTexture = createCircleTexture(20, Color(1f, 1f, 1f, 0.7f))

        val style = Touchpad.TouchpadStyle().apply {
            background = TextureRegionDrawable(TextureRegion(bgTexture))
            knob = TextureRegionDrawable(TextureRegion(knobTexture))
        }

        val touchpad = Touchpad(deadzoneRadius, style).apply {
            setBounds(15f, 15f, 48f, 48f) // Позиция и размер под ваш экран 320x180
        }

        return Pair(touchpad, listOf(bgTexture, knobTexture))
    }

    private fun createCircleTexture(size: Int, color: Color): Texture {
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pixmap.setColor(color)
        val radius = size / 2
        pixmap.fillCircle(radius, radius, radius - 1)
        val texture = Texture(pixmap)
        pixmap.dispose() // Очищаем Pixmap сразу после создания Texture
        return texture
    }
}
