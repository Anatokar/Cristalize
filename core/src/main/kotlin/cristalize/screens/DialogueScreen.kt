package cristalize.screens

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.FitViewport
import cristalize.utils.GameConfig
import cristalize.world.Npc

class DialogueScreen(
    private val game: Game,
    private val previousScreen: GameScreen,
    private val npc: Npc
) : ScreenAdapter() {

    private val stage = Stage(
        FitViewport(GameConfig.WIDTH.toFloat(), GameConfig.HEIGHT.toFloat())
    )
    private val shapeRenderer = ShapeRenderer()
    private val font = BitmapFont().apply {
        data.setScale(0.7f)
    }
    private val generatedTextures = mutableListOf<Texture>()

    private lateinit var dialogueLabel: Label

    override fun show() {
        Gdx.input.inputProcessor = stage
        setupUI()
    }

    private fun setupUI() {
        val nameStyle = Label.LabelStyle(font, Color.GREEN)
        val textStyle = Label.LabelStyle(font, Color.WHITE)

        val btnBg = createColorTexture(Color(0.2f, 0.2f, 0.3f, 1f))
        val btnDown = createColorTexture(Color(0.4f, 0.4f, 0.6f, 1f))

        val buttonStyle = TextButton.TextButtonStyle().apply {
            this.font = this@DialogueScreen.font
            fontColor = Color.WHITE
            up = TextureRegionDrawable(TextureRegion(btnBg))
            down = TextureRegionDrawable(TextureRegion(btnDown))
        }

        val nameLabel = Label("[ ${npc.name} ]", nameStyle)

        dialogueLabel = Label(npc.greeting, textStyle).apply {
            wrap = true // Перенос длинных строк по ширине экрана
            setAlignment(Align.center)
        }

        val talkBtn = TextButton("TALK", buttonStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    dialogueLabel.setText(npc.talkResponse)
                }
            })
        }

        val leaveBtn = TextButton("LEAVE", buttonStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    closeDialogue()
                }
            })
        }

        val buttonTable = Table().apply {
            add(talkBtn).width(70f).height(24f).padRight(10f)
            add(leaveBtn).width(70f).height(24f)
        }

        val rootTable = Table().apply {
            setFillParent(true)
            pad(8f)
            add(nameLabel).top().row()
            add(dialogueLabel).width(GameConfig.WIDTH - 32f).expandY().center().row()
            add(buttonTable).bottom().padBottom(4f)
        }

        stage.addActor(rootTable)
    }

    private fun closeDialogue() {
        // Даем 1.5 секунды задержки, чтобы игрок успел отойти от NPC и диалог не открылся снова
        npc.talkCooldown = 1.5f
        game.setScreen(previousScreen)
        dispose()
    }

    private fun createColorTexture(color: Color): Texture {
        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(color)
        pixmap.fill()
        val texture = Texture(pixmap)
        pixmap.dispose()
        generatedTextures.add(texture)
        return texture
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.05f, 0.08f, 0.06f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        // Рисуем силуэт союзника по центру экрана (зеленый квадрат)
        shapeRenderer.projectionMatrix = stage.camera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.setColor(0.2f, 0.85f, 0.4f, 1f)
        shapeRenderer.rect(GameConfig.WIDTH / 2f - 16f, GameConfig.HEIGHT / 2f + 18f, 32f, 32f)
        shapeRenderer.end()

        stage.act(delta)
        stage.draw()
    }

    override fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        stage.dispose()
        shapeRenderer.dispose()
        font.dispose()
        generatedTextures.forEach { it.dispose() }
    }
}
