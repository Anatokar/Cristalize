package cristalize.screens

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Slider
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Scaling
import com.badlogic.gdx.utils.viewport.FitViewport
import cristalize.utils.Assets
import cristalize.utils.AudioManager
import cristalize.utils.GameConfig
import cristalize.utils.SaveManager
import cristalize.utils.SettingsManager
import kotlin.math.roundToInt

class SettingsScreen(
    private val game: Game
) : ScreenAdapter() {

    private val stage = Stage(
        FitViewport(GameConfig.WIDTH.toFloat(), GameConfig.HEIGHT.toFloat())
    )
    private val titleFont = BitmapFont().apply {
        data.setScale(0.75f)
    }
    private val optionFont = BitmapFont().apply {
        data.setScale(0.48f)
    }
    private val generatedTextures = mutableListOf<Texture>()

    private lateinit var musicLabel: Label
    private lateinit var sfxLabel: Label
    private lateinit var vibroBtn: TextButton
    private lateinit var resetBtn: TextButton

    override fun show() {
        Gdx.input.inputProcessor = stage
        setupUI()
    }

    private fun setupUI() {
        val bgImage = Image(Assets.menuBgTex).apply {
            setFillParent(true)
            setScaling(Scaling.fill)
        }
        stage.addActor(bgImage)

        val titleStyle = Label.LabelStyle(titleFont, Color(0.45f, 0.9f, 1f, 1f))
        val titleLabel = Label("SETTINGS", titleStyle).apply {
            setAlignment(Align.center)
        }

        val labelStyle = Label.LabelStyle(optionFont, Color.WHITE)
        val optionStyle = TextButton.TextButtonStyle().apply {
            font = optionFont
            fontColor = Color.WHITE
            downFontColor = Color.YELLOW
        }
        val dangerStyle = TextButton.TextButtonStyle().apply {
            font = optionFont
            fontColor = Color(1f, 0.45f, 0.45f, 1f)
            downFontColor = Color.YELLOW
        }

        // Создаём пиксельный стиль для ползунков
        val sliderStyle = createPixelSliderStyle()

        // 1. Ползунок музыки
        musicLabel = Label("", labelStyle)
        val musicSlider = Slider(0f, 1f, 0.05f, false, sliderStyle).apply {
            value = SettingsManager.musicVolume
            addListener(object : ChangeListener() {
                override fun changed(event: ChangeEvent?, actor: Actor?) {
                    SettingsManager.setMusicVolume(value)
                    updateLabels()
                }
            })
        }

        // 2. Ползунок звуковых эффектов
        sfxLabel = Label("", labelStyle)
        val sfxSlider = Slider(0f, 1f, 0.05f, false, sliderStyle).apply {
            value = SettingsManager.sfxVolume
            addListener(object : ChangeListener() {
                override fun changed(event: ChangeEvent?, actor: Actor?) {
                    SettingsManager.setSfxVolume(value)
                    updateLabels()
                    // Проигрываем тестовый клик только в момент отпускания ползунка
                    if (!isDragging) {
                        AudioManager.playClick()
                    }
                }
            })
        }

        // 3. Переключатель вибрации
        vibroBtn = TextButton("", optionStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    SettingsManager.toggleVibration()
                    updateLabels()
                }
            })
        }

        // 4. Сброс сохранения
        resetBtn = TextButton("* RESET SAVE DATA", dangerStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    SaveManager.clearSave()
                    resetBtn.setText("* SAVE CLEARED!")
                }
            })
        }

        updateLabels()

        val boxPatch = NinePatch(Assets.dialogBoxTex, 3, 3, 3, 3)
        val boxBg = NinePatchDrawable(boxPatch)

        val settingsBox = Table().apply {
            background = boxBg
            pad(5f, 8f, 5f, 8f)
            
            add(musicLabel).width(62f).left().padRight(6f)
            add(musicSlider).width(64f).height(10f).padBottom(4f).row()

            add(sfxLabel).width(62f).left().padRight(6f)
            add(sfxSlider).width(64f).height(10f).padBottom(4f).row()

            add(vibroBtn).colspan(2).left().padBottom(4f).row()
            add(resetBtn).colspan(2).left()
        }


        val backBtnStyle = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(Assets.btnMenuTex))
            down = TextureRegionDrawable(TextureRegion(Assets.btnMenuDownTex))
        }
        val backBtn = ImageButton(backBtnStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.setScreen(MainMenuScreen(game))
                    dispose()
                }
            })
        }

        val rootTable = Table().apply {
            setFillParent(true)
            pad(4f)
            add(titleLabel).top().padTop(1f).row()
            add(settingsBox).expandY().center().row()
            add(backBtn).size(72f, 15f).bottom().padBottom(2f)
        }

        stage.addActor(rootTable)
    }

    private fun createPixelSliderStyle(): Slider.SliderStyle {
        // Тёмно-серая полоска фона ползунка (высота 4px)
        val bgTex = createRectTexture(1, 4, Color(0.22f, 0.22f, 0.28f, 1f))
        // Голубая заполненная часть слева от бегунка (высота 4px)
        val fillTex = createRectTexture(1, 4, Color(0.35f, 0.85f, 1f, 1f))
        // Белый квадратный бегунок (6x10 px, чтобы удобно цеплять пальцем)
        val knobTex = createRectTexture(6, 10, Color.WHITE)
        val knobDownTex = createRectTexture(6, 10, Color.YELLOW)

        return Slider.SliderStyle().apply {
            background = TextureRegionDrawable(TextureRegion(bgTex))
            knobBefore = TextureRegionDrawable(TextureRegion(fillTex))
            knob = TextureRegionDrawable(TextureRegion(knobTex))
            knobDown = TextureRegionDrawable(TextureRegion(knobDownTex))
        }
    }

    private fun createRectTexture(w: Int, h: Int, color: Color): Texture {
        val pixmap = Pixmap(w, h, Pixmap.Format.RGBA8888).apply {
            setColor(color)
            fill()
        }
        val tex = Texture(pixmap).apply {
            setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
        }
        pixmap.dispose()
        generatedTextures.add(tex)
        return tex
    }

    private fun updateLabels() {
        val musicPct = (SettingsManager.musicVolume * 100).roundToInt()
        val sfxPct = (SettingsManager.sfxVolume * 100).roundToInt()
        val vibroText = if (SettingsManager.vibrationEnabled) "ON" else "OFF"

        musicLabel.setText("MUSIC: $musicPct%")
        sfxLabel.setText("SFX: $sfxPct%")
        vibroBtn.setText("* VIBRATION: $vibroText")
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
        optionFont.dispose()
        generatedTextures.forEach { it.dispose() }
    }
}
