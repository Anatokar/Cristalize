package cristalize.screens

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Scaling
import com.badlogic.gdx.utils.viewport.FitViewport
import cristalize.utils.Assets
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
    private val font = BitmapFont().apply {
        data.setScale(0.5f)
    }

    private lateinit var dialogueLabel: Label

    override fun show() {
        Gdx.input.inputProcessor = stage
        setupUI()
    }

    private fun setupUI() {
        val nameStyle = Label.LabelStyle(font, Color(0.3f, 0.95f, 0.45f, 1f))
        val textStyle = Label.LabelStyle(font, Color.WHITE)

        // Единая рамка для текстового окна и окна кнопок
        val boxPatch = NinePatch(Assets.dialogBoxTex, 3, 3, 3, 3)
        val dialogBg = NinePatchDrawable(boxPatch)

        val talkBtnStyle = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(Assets.btnTalkTex))
            down = TextureRegionDrawable(TextureRegion(Assets.btnTalkDownTex))
        }
        val leaveBtnStyle = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(Assets.btnLeaveTex))
            down = TextureRegionDrawable(TextureRegion(Assets.btnLeaveDownTex))
        }

        // 1. Верхний блок по центру: портрет + имя NPC
        val portraitImage = Image(npc.portrait ?: Assets.npcTex).apply {
            setScaling(Scaling.fit)
        }
        val nameLabel = Label(npc.name.uppercase(), nameStyle)

        val headerTable = Table().apply {
            add(nameLabel).center().padBottom(1f).row()
            add(portraitImage).size(24f, 24f)
        }

        // 2. Средний блок: dialog box с текстом реплики NPC
        dialogueLabel = Label("* ${npc.greeting}", textStyle).apply {
            wrap = true
            setAlignment(Align.topLeft)
        }

        val textDialogBox = Table().apply {
            background = dialogBg
            pad(5f)
            add(dialogueLabel).expand().fill().top().left()
        }

        // 3. Нижний блок: отдельный dialog box для кнопок
        val talkBtn = ImageButton(talkBtnStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    dialogueLabel.setText("* ${npc.talkResponse}")
                }
            })
        }

        val leaveBtn = ImageButton(leaveBtnStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    closeDialogue()
                }
            })
        }

        val buttonDialogBox = Table().apply {
            background = dialogBg
            pad(4f)
            add(talkBtn).size(64f, 16f).padRight(10f)
            add(leaveBtn).size(64f, 16f)
        }

        // Собираем все три блока вертикально по центру
        val rootTable = Table().apply {
            setFillParent(true)
            pad(4f)
            add(headerTable).center().padBottom(3f).row()
            add(textDialogBox).expand().fill().padBottom(3f).row()
            add(buttonDialogBox).fillX()
        }

        stage.addActor(rootTable)
    }

    private fun closeDialogue() {
        npc.talkCooldown = 1.5f
        game.setScreen(previousScreen)
        dispose()
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.03f, 0.03f, 0.05f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        stage.act(delta)
        stage.draw()
    }

    override fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        stage.dispose()
        font.dispose()
    }
}
