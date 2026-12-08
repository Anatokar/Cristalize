package cristalize.screens

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.viewport.FitViewport
import cristalize.utils.Assets
import cristalize.utils.GameConfig
import cristalize.utils.JoystickFactory
import cristalize.world.Enemy
import cristalize.world.GameWorld

class GameScreen(
    private val game: Game
) : ScreenAdapter() {

    private val camera = OrthographicCamera()
    private val viewport = FitViewport(
        GameConfig.WIDTH.toFloat(),
        GameConfig.HEIGHT.toFloat(),
        camera
    )

    private val stage = Stage(
        FitViewport(GameConfig.WIDTH.toFloat(), GameConfig.HEIGHT.toFloat())
    )
    private val joystickData = JoystickFactory.createTouchpad()
    private val touchpad = joystickData.first
    private val generatedTextures = joystickData.second

    private val batch = SpriteBatch()
    val world = GameWorld()
    private val font = BitmapFont().apply {
        data.setScale(0.55f)
    }

    private var isPaused = false
    private var uiInitialized = false
    private lateinit var pauseOverlay: Table
    private lateinit var pauseBtn: ImageButton

    override fun show() {
        camera.position.set(
            world.player.bounds.x + world.player.bounds.width / 2f,
            world.player.bounds.y + world.player.bounds.height / 2f,
            0f
        )
        camera.update()

        stage.cancelTouchFocus()

        if (!uiInitialized) {
            setupUI()
            uiInitialized = true
        }

        Gdx.input.inputProcessor = stage
    }

    private fun setupUI() {
        // 1. Джойстик (уже имеет свои координаты в левом нижнем углу)
        stage.addActor(touchpad)

        // 2. Кнопка паузы в правом верхнем углу
        val pauseBtnStyle = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(Assets.btnPauseTex))
            down = TextureRegionDrawable(TextureRegion(Assets.btnPauseDownTex))
        }
        pauseBtn = ImageButton(pauseBtnStyle).apply {
            setSize(14f, 14f)
            setPosition(GameConfig.WIDTH - 18f, GameConfig.HEIGHT - 18f)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    setPaused(true)
                }
            })
        }
        stage.addActor(pauseBtn)

        // 3. Окно паузы по центру экрана
        val boxPatch = NinePatch(Assets.dialogBoxTex, 3, 3, 3, 3)
        val boxBg = NinePatchDrawable(boxPatch)

        val titleLabel = Label("PAUSED", Label.LabelStyle(font, Color.WHITE))

        val resumeBtnStyle = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(Assets.btnResumeTex))
            down = TextureRegionDrawable(TextureRegion(Assets.btnResumeDownTex))
        }
        val menuBtnStyle = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(Assets.btnMenuTex))
            down = TextureRegionDrawable(TextureRegion(Assets.btnMenuDownTex))
        }

        val resumeBtn = ImageButton(resumeBtnStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    setPaused(false)
                }
            })
        }

        val menuBtn = ImageButton(menuBtnStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.setScreen(MainMenuScreen(game))
                    dispose()
                }
            })
        }

        val pauseBox = Table().apply {
            background = boxBg
            pad(6f, 10f, 6f, 10f)
            add(titleLabel).padBottom(5f).row()
            add(resumeBtn).size(72f, 15f).padBottom(4f).row()
            add(menuBtn).size(72f, 15f)
        }

        pauseOverlay = Table().apply {
            setFillParent(true)
            isVisible = false
            add(pauseBox).center()
        }
        stage.addActor(pauseOverlay)
    }

    private fun setPaused(paused: Boolean) {
        isPaused = paused
        stage.cancelTouchFocus() // Сбрасываем джойстик, чтобы персонаж не застрял в движении
        pauseOverlay.isVisible = paused
        touchpad.isVisible = !paused
        pauseBtn.isVisible = !paused
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.08f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        val safeDelta = delta.coerceAtMost(0.05f)

        // Обновляем мир только если игра НЕ на паузе
        if (!isPaused) {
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

            val collidedSave = world.checkSavePointCollision()
            if (collidedSave != null) {
                stage.cancelTouchFocus()
                game.setScreen(SaveScreen(game, this, collidedSave))
                return
            }

            updateCamera(safeDelta)
        }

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

        val lerp = 8f * delta
        camera.position.x += (targetX - camera.position.x) * lerp
        camera.position.y += (targetY - camera.position.y) * lerp

        val halfW = camera.viewportWidth / 2f
        val halfH = camera.viewportHeight / 2f
        camera.position.x = MathUtils.clamp(camera.position.x, halfW, GameConfig.MAP_WIDTH - halfW)
        camera.position.y = MathUtils.clamp(camera.position.y, halfH, GameConfig.MAP_HEIGHT - halfH)

        camera.update()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, false)
        stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        batch.dispose()
        stage.dispose()
        font.dispose()
        generatedTextures.forEach { it.dispose() }
    }

    fun removeEnemy(enemy: Enemy) {
        world.enemies.remove(enemy)
    }
}
