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
import cristalize.utils.SaveManager
import cristalize.world.SavePoint

class SaveScreen(
    private val game: Game,
    private val previousScreen: GameScreen,
    private val savePoint: SavePoint
) : ScreenAdapter() {

    private val stage = Stage(
        FitViewport(GameConfig.WIDTH.toFloat(), GameConfig.HEIGHT.toFloat())
    )
    private val font = BitmapFont().apply {
        data.setScale(0.5f)
    }

    private lateinit var infoLabel: Label
    private lateinit var hpLabel: Label

    override fun show() {
        Gdx.input.inputProcessor = stage

        // Восстанавливаем здоровье игрока при касании кристалла
        val player = previousScreen.world.player
        player.hp = player.maxHp

        setupUI()
    }

    private fun setupUI() {
        val player = previousScreen.world.player
        val titleStyle = Label.LabelStyle(font, Color(0.3f, 0.9f, 1f, 1f))
        val textStyle = Label.LabelStyle(font, Color.WHITE)
        val hpStyle = Label.LabelStyle(font, Color(0.35f, 0.95f, 0.45f, 1f))

        val boxPatch = NinePatch(Assets.dialogBoxTex, 3, 3, 3, 3)
        val dialogBg = NinePatchDrawable(boxPatch)

        val saveBtnStyle = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(Assets.btnSaveTex))
            down = TextureRegionDrawable(TextureRegion(Assets.btnSaveDownTex))
        }
        val leaveBtnStyle = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(Assets.btnLeaveTex))
            down = TextureRegionDrawable(TextureRegion(Assets.btnLeaveDownTex))
        }

        // Верх: иконка кристалла и название локации
        val crystalImg = Image(Assets.savePointTex).apply { setScaling(Scaling.fit) }
        val locationLabel = Label(savePoint.locationName.uppercase(), titleStyle)
        hpLabel = Label("HP RESTORED! (${player.hp}/${player.maxHp})", hpStyle)

        val headerTable = Table().apply {
            add(crystalImg).size(20f, 20f).padBottom(1f).row()
            add(locationLabel).row()
            add(hpLabel)
        }

        // Центр: текст в рамке
        infoLabel = Label("* ${savePoint.description}", textStyle).apply {
            wrap = true
            setAlignment(Align.topLeft)
        }

        val textBox = Table().apply {
            background = dialogBg
            pad(5f)
            add(infoLabel).expand().fill().top().left()
        }

        // Низ: кнопки SAVE и LEAVE
        val saveBtn = ImageButton(saveBtnStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    SaveManager.saveGame(previousScreen.world)
                    infoLabel.setText("* File saved!")
                    infoLabel.style.fontColor = Color.YELLOW
                }
            })
        }

        val leaveBtn = ImageButton(leaveBtnStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    savePoint.cooldown = 1.5f
                    game.setScreen(previousScreen)
                    dispose()
                }
            })
        }

        val buttonBox = Table().apply {
            background = dialogBg
            pad(4f)
            add(saveBtn).size(64f, 16f).padRight(10f)
            add(leaveBtn).size(64f, 16f)
        }

        val rootTable = Table().apply {
            setFillParent(true)
            pad(4f)
            add(headerTable).center().padBottom(2f).row()
            add(textBox).expand().fill().padBottom(3f).row()
            add(buttonBox).fillX()
        }

        stage.addActor(rootTable)
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.02f, 0.03f, 0.05f, 1f)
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
