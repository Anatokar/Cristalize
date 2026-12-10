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
import cristalize.world.CutsceneSlide

class MainMenuScreen(
    private val game: Game
) : ScreenAdapter() {

    private val stage = Stage(
        FitViewport(GameConfig.WIDTH.toFloat(), GameConfig.HEIGHT.toFloat())
    )
    private val titleFont = BitmapFont().apply {
        data.setScale(0.95f)
    }
    private val infoFont = BitmapFont().apply {
        data.setScale(0.45f)
    }

    private lateinit var infoLabel: Label

    override fun show() {
        Gdx.input.inputProcessor = stage
        setupUI()
    }

    private fun setupUI() {
        // 1. Фоновая картинка на весь экран (224x126)
        val backgroundImage = Image(Assets.menuBgTex).apply {
            setFillParent(true)
            setScaling(Scaling.fill)
        }
        stage.addActor(backgroundImage)

        val titleStyle = Label.LabelStyle(titleFont, Color(0.45f, 0.9f, 1f, 1f))
        val infoStyle = Label.LabelStyle(infoFont, Color.LIGHT_GRAY)

        // Общая рамка dialog_box для колонки кнопок
        val boxPatch = NinePatch(Assets.dialogBoxTex, 3, 3, 3, 3)
        val boxBg = NinePatchDrawable(boxPatch)

        // 2. Заголовок игры сверху по центру
        val titleLabel = Label("CRISTALIZE", titleStyle).apply {
            setAlignment(Align.center)
        }

        // Строка подсказки снизу (для кнопок Load / Settings)
        infoLabel = Label("", infoStyle).apply {
            setAlignment(Align.center)
        }

        // 3. Создаём 4 кнопки меню
        val newGameBtn = createMenuButton(Assets.btnNewGameTex, Assets.btnNewGameDownTex) {
            val introSlides = listOf(
                CutsceneSlide(
                    text = "Long ago, the world was powered by ancient Crystals...",
                    image = Assets.menuBgTex // Сюда подставите картинку intro_1.png
                ),
                CutsceneSlide(
                    text = "One day, the Great Crystal shattered into pieces.",
                    image = Assets.enemyTex  // Сюда подставите картинку intro_2.png
                ),
                CutsceneSlide(
                    text = "Now, only you can restore the light.",
                    image = Assets.playerTex
                )
            )

            game.setScreen(CutsceneScreen(game, introSlides) {
                // Что произойдет после окончания всех слайдов:
                game.setScreen(GameScreen(game))
            })
            dispose()
        }


        val loadBtn = createMenuButton(Assets.btnLoadTex, Assets.btnLoadDownTex) {
            if (SaveManager.hasSave()) {
                val loadedGame = GameScreen(game)
                SaveManager.loadGame(loadedGame.world)
                game.setScreen(loadedGame)
                dispose()
            } else {
                infoLabel.setText("* No save file found yet!")
            }
        }

        val settingsBtn = createMenuButton(Assets.btnSettingsTex, Assets.btnSettingsDownTex) {
            game.setScreen(SettingsScreen(game))
            dispose()
        }

        val exitBtn = createMenuButton(Assets.btnExitTex, Assets.btnExitDownTex) {
            Gdx.app.exit()
        }

        // Отдельный box с колонкой кнопок по центру
        val menuBox = Table().apply {
            background = boxBg
            pad(5f, 8f, 5f, 8f)
            add(newGameBtn).size(80f, 14f).padBottom(3f).row()
            add(loadBtn).size(80f, 14f).padBottom(3f).row()
            add(settingsBtn).size(80f, 14f).padBottom(3f).row()
            add(exitBtn).size(80f, 14f)
        }

        // Компонуем весь экран
        val rootTable = Table().apply {
            setFillParent(true)
            pad(4f)
            add(titleLabel).top().padTop(3f).row()
            add(menuBox).expandY().center().row()
            add(infoLabel).bottom().height(8f)
        }

        stage.addActor(rootTable)
    }

    private fun createMenuButton(
        upTex: com.badlogic.gdx.graphics.Texture,
        downTex: com.badlogic.gdx.graphics.Texture,
        onClick: () -> Unit
    ): ImageButton {
        val style = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(upTex))
            down = TextureRegionDrawable(TextureRegion(downTex))
        }
        return ImageButton(style).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    onClick()
                }
            })
        }
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.02f, 0.02f, 0.04f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        stage.act(delta)
        stage.draw()
    }

    override fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        stage.dispose()
        titleFont.dispose()
        infoFont.dispose()
    }
}
