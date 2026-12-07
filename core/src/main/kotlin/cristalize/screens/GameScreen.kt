package cristalize.screens

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.utils.viewport.FitViewport
import cristalize.utils.GameConfig
import cristalize.utils.JoystickFactory
import cristalize.world.Enemy
import cristalize.world.GameWorld

class GameScreen(
    private val game: Game
) : ScreenAdapter() {

    // Камера и вьюпорт для игрового мира
    private val camera = OrthographicCamera()
    private val viewport = FitViewport(
        GameConfig.WIDTH.toFloat(),
        GameConfig.HEIGHT.toFloat(),
        camera
    )

    // Отдельный вьюпорт для UI, чтобы джойстик оставался на месте
    private val stage = Stage(
        FitViewport(GameConfig.WIDTH.toFloat(), GameConfig.HEIGHT.toFloat())
    )
    private val joystickData = JoystickFactory.createTouchpad()
    private val touchpad = joystickData.first
    private val generatedTextures = joystickData.second

    private val batch = SpriteBatch()
    private val world = GameWorld()

    override fun show() {
        camera.position.set(
            world.player.bounds.x + world.player.bounds.width / 2f,
            world.player.bounds.y + world.player.bounds.height / 2f,
            0f
        )
        camera.update()

        stage.cancelTouchFocus()

        if (!stage.actors.contains(touchpad, true)) {
            stage.addActor(touchpad)
        }

        Gdx.input.inputProcessor = stage
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.08f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        val safeDelta = delta.coerceAtMost(0.05f)

        world.update(safeDelta, touchpad.knobPercentX, touchpad.knobPercentY)
        val collidedEnemy = world.checkEnemyCollision()
        if (collidedEnemy != null) {
            stage.cancelTouchFocus()
            game.setScreen(BattleScreen(game, this, collidedEnemy))
            return
        }

        val collidedNpc = world.checkNpcCollision()
        if (collidedNpc != null) {
            stage.cancelTouchFocus()
            game.setScreen(DialogueScreen(game, this, collidedNpc))
            return
        }

        updateCamera(safeDelta)

        viewport.apply()
        batch.projectionMatrix = camera.combined
        world.render(batch)

        stage.viewport.apply()
        stage.act(safeDelta)
        stage.draw()
    }

    private fun updateCamera(delta: Float) {
        val targetX = world.player.bounds.x + world.player.bounds.width / 2f
        val targetY = world.player.bounds.y + world.player.bounds.height / 2f

        // Плавное следование (коэффициент 8f задает скорость отклика)
        val lerp = 8f * delta
        camera.position.x += (targetX - camera.position.x) * lerp
        camera.position.y += (targetY - camera.position.y) * lerp

        // Ограничиваем камеру границами карты, чтобы не показывать пустоту за краем
        val halfW = camera.viewportWidth / 2f
        val halfH = camera.viewportHeight / 2f
        camera.position.x = MathUtils.clamp(camera.position.x, halfW, GameConfig.MAP_WIDTH - halfW)
        camera.position.y = MathUtils.clamp(camera.position.y, halfH, GameConfig.MAP_HEIGHT - halfH)

        camera.update()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, false) // false, чтобы не сбрасывать позицию камеры в центр
        stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        batch.dispose()
        stage.dispose()
        generatedTextures.forEach { it.dispose() }
    }

    fun removeEnemy(enemy: Enemy) {
        world.enemies.remove(enemy)
    }
}
