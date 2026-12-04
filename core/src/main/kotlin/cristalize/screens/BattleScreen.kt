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
import com.badlogic.gdx.utils.Timer
import com.badlogic.gdx.utils.viewport.FitViewport
import cristalize.utils.GameConfig
import cristalize.world.Enemy

class BattleScreen(
    private val game: Game,
    private val previousScreen: GameScreen,
    private val enemy: Enemy
) : ScreenAdapter() {

    private enum class BattleState {
        PLAYER_TURN,
        ENEMY_TURN,
        VICTORY,
        DEFEAT
    }

    private var state = BattleState.PLAYER_TURN
    private var playerHp = 20
    private val playerMaxHp = 20

    private val stage = Stage(
        FitViewport(GameConfig.WIDTH.toFloat(), GameConfig.HEIGHT.toFloat())
    )
    private val shapeRenderer = ShapeRenderer()
    private val font = BitmapFont().apply {
        data.setScale(0.7f)
    }
    private val generatedTextures = mutableListOf<Texture>()

    private lateinit var statusLabel: Label
    private lateinit var hpLabel: Label
    private lateinit var buttonTable: Table

    override fun show() {
        Gdx.input.inputProcessor = stage
        setupUI()
    }

    private fun setupUI() {
        val labelStyle = Label.LabelStyle(font, Color.WHITE)
        val btnBg = createColorTexture(Color(0.2f, 0.2f, 0.3f, 1f))
        val btnDown = createColorTexture(Color(0.4f, 0.4f, 0.6f, 1f))

        val buttonStyle = TextButton.TextButtonStyle().apply {
            this.font = this@BattleScreen.font
            fontColor = Color.WHITE
            up = TextureRegionDrawable(TextureRegion(btnBg))
            down = TextureRegionDrawable(TextureRegion(btnDown))
        }

        statusLabel = Label("${enemy.name} attacks you!", labelStyle)
        hpLabel = Label("Player HP: $playerHp/$playerMaxHp  |  ${enemy.name} HP: ${enemy.hp}/${enemy.maxHp}", labelStyle)

        val attackBtn = TextButton("FIGHT", buttonStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (state == BattleState.PLAYER_TURN) onPlayerAttack()
                }
            })
        }

        val spareBtn = TextButton("MERCY", buttonStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (state == BattleState.PLAYER_TURN) onPlayerSpare()
                }
            })
        }

        buttonTable = Table().apply {
            add(attackBtn).width(70f).height(24f).padRight(10f)
            add(spareBtn).width(70f).height(24f)
        }

        val rootTable = Table().apply {
            setFillParent(true)
            pad(8f)
            add(hpLabel).top().row()
            add(statusLabel).expandY().center().row()
            add(buttonTable).bottom().padBottom(4f)
        }

        stage.addActor(rootTable)
    }

    private fun onPlayerAttack() {
        val damage = 10
        enemy.hp = (enemy.hp - damage).coerceAtLeast(0)
        updateHpText()

        if (enemy.hp <= 0) {
            state = BattleState.VICTORY
            statusLabel.setText("Victory! ${enemy.name} defeated.")
            buttonTable.isVisible = false
            finishBattleAfterDelay(victory = true)
        } else {
            statusLabel.setText("You dealt $damage damage!")
            startEnemyTurn()
        }
    }

    private fun onPlayerSpare() {
        if (enemy.hp <= enemy.maxHp / 2) {
            state = BattleState.VICTORY
            statusLabel.setText("You spared ${enemy.name}!")
            buttonTable.isVisible = false
            finishBattleAfterDelay(victory = true)
        } else {
            statusLabel.setText("${enemy.name} won't accept mercy!")
            startEnemyTurn()
        }
    }

    private fun startEnemyTurn() {
        state = BattleState.ENEMY_TURN
        buttonTable.isVisible = false

        Timer.schedule(object : Timer.Task() {
            override fun run() {
                playerHp = (playerHp - enemy.attack).coerceAtLeast(0)
                updateHpText()

                if (playerHp <= 0) {
                    state = BattleState.DEFEAT
                    statusLabel.setText("Game Over...")
                    finishBattleAfterDelay(victory = false)
                } else {
                    statusLabel.setText("${enemy.name} hits for ${enemy.attack} DMG! Your turn.")
                    state = BattleState.PLAYER_TURN
                    buttonTable.isVisible = true
                }
            }
        }, 1.0f)
    }

    private fun finishBattleAfterDelay(victory: Boolean) {
        Timer.schedule(object : Timer.Task() {
            override fun run() {
                if (victory) {
                    previousScreen.removeEnemy(enemy)
                    game.setScreen(previousScreen)
                } else {
                    game.setScreen(GameScreen(game))
                }
                dispose()
            }
        }, 1.5f)
    }

    private fun updateHpText() {
        hpLabel.setText("Player HP: $playerHp/$playerMaxHp  |  ${enemy.name} HP: ${enemy.hp}/${enemy.maxHp}")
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
        Gdx.gl.glClearColor(0.08f, 0.04f, 0.08f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        shapeRenderer.projectionMatrix = stage.camera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.setColor(0.9f, 0.2f, 0.2f, 1f)
        shapeRenderer.rect(GameConfig.WIDTH / 2f - 16f, GameConfig.HEIGHT / 2f + 10f, 32f, 32f)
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
