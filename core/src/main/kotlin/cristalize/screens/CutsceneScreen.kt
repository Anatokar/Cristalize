package cristalize.screens

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Scaling
import com.badlogic.gdx.utils.viewport.FitViewport
import cristalize.utils.Assets
import cristalize.utils.GameConfig
import cristalize.world.CutsceneSlide

class CutsceneScreen(
    private val game: Game,
    private val slides: List<CutsceneSlide>,
    private val onFinished: () -> Unit
) : ScreenAdapter() {

    private val stage = Stage(
        FitViewport(GameConfig.WIDTH.toFloat(), GameConfig.HEIGHT.toFloat())
    )
    private val font = BitmapFont().apply {
        data.setScale(0.5f)
    }

    private var currentIndex = 0
    private var displayedChars = 0f
    private val charsPerSecond = 28f // Скорость побуквенной печати текста

    private lateinit var slideImage: Image
    private lateinit var textLabel: Label
    private lateinit var hintLabel: Label

    override fun show() {
        Gdx.input.inputProcessor = stage
        setupUI()
        showSlide(0)
    }

    private fun setupUI() {
        val textStyle = Label.LabelStyle(font, Color.WHITE)
        val hintStyle = Label.LabelStyle(font, Color.GRAY)

        val boxPatch = NinePatch(Assets.dialogBoxTex, 3, 3, 3, 3)
        val dialogBg = NinePatchDrawable(boxPatch)

        // 1. Картинка слайда сверху по центру (размер 160x64 под экран 224x126)
        slideImage = Image().apply {
            setScaling(Scaling.fit)
        }

        // 2. Текст в рамке dialog_box снизу
        textLabel = Label("", textStyle).apply {
            wrap = true
            setAlignment(Align.topLeft)
        }

        hintLabel = Label("[ TAP ]", hintStyle).apply {
            setAlignment(Align.bottomRight)
        }

        val textBox = Table().apply {
            background = dialogBg
            pad(5f)
            add(textLabel).expand().fill().top().left().row()
            add(hintLabel).right().bottom()
        }

        val rootTable = Table().apply {
            setFillParent(true)
            pad(5f)
            add(slideImage).size(160f, 62f).center().padBottom(4f).row()
            add(textBox).expand().fill()
        }

        stage.addActor(rootTable)

        // Обработка нажатия в любое место экрана для пропуска печати или перехода дальше
        stage.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                onScreenTapped()
            }
        })
    }

    private fun showSlide(index: Int) {
        if (index >= slides.size) {
            onFinished()
            dispose()
            return
        }

        currentIndex = index
        displayedChars = 0f

        val slide = slides[currentIndex]
        if (slide.image != null) {
            slideImage.drawable = Image(slide.image).drawable
            slideImage.isVisible = true
        } else {
            slideImage.isVisible = false
        }
        textLabel.setText("")
    }

    private fun onScreenTapped() {
        val fullText = slides[currentIndex].text
        if (displayedChars < fullText.length) {
            // Если текст еще печатается — мгновенно показываем всю фразу целиком
            displayedChars = fullText.length.toFloat()
            textLabel.setText(fullText)
        } else {
            // Если фраза уже напечатана — переходим к следующему слайду
            showSlide(currentIndex + 1)
        }
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.02f, 0.02f, 0.03f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        // Побуквенное появление текста (как в Undertale)
        if (currentIndex < slides.size) {
            val fullText = slides[currentIndex].text
            if (displayedChars < fullText.length) {
                displayedChars = (displayedChars + charsPerSecond * delta)
                    .coerceAtMost(fullText.length.toFloat())
                textLabel.setText(fullText.substring(0, displayedChars.toInt()))
            }
        }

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
