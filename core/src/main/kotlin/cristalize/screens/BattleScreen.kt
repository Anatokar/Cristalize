package cristalize.screens

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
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
import com.badlogic.gdx.utils.Timer
import com.badlogic.gdx.utils.viewport.FitViewport
import cristalize.utils.Assets
import cristalize.utils.GameConfig
import cristalize.world.Enemy
import cristalize.world.Npc
import cristalize.world.PatternGridMinigame
import kotlin.math.roundToInt

class BattleScreen(
    private val game: Game,
    private val previousScreen: GameScreen,
    private val enemy: Enemy,
    private val allies: List<Npc> = emptyList()
) : ScreenAdapter() {

    private enum class BattleState {
        PLAYER_TURN,
        PLAYER_MINIGAME,
        ENEMY_TURN,
        VICTORY,
        DEFEAT
    }

    private var state = BattleState.PLAYER_TURN

    private val stage = Stage(
        FitViewport(GameConfig.WIDTH.toFloat(), GameConfig.HEIGHT.toFloat())
    )
    private val shapeRenderer = ShapeRenderer()
    private val font = BitmapFont().apply {
        data.setScale(0.5f)
    }

    private var activeMinigame: PatternGridMinigame? = null
    private val touchPoint = Vector2()

    private lateinit var statusLabel: Label
    private lateinit var playerHpLabel: Label
    private lateinit var enemyHpLabel: Label
    private lateinit var buttonDialogBox: Table

    override fun show() {
        Gdx.input.inputProcessor = stage
        setupUI()
    }

    private fun setupUI() {
        val player = previousScreen.world.player
        val whiteStyle = Label.LabelStyle(font, Color.WHITE)
        val greenStyle = Label.LabelStyle(font, Color(0.35f, 0.95f, 0.45f, 1f))
        val redStyle = Label.LabelStyle(font, Color(1f, 0.35f, 0.35f, 1f))

        val boxPatch = NinePatch(Assets.dialogBoxTex, 3, 3, 3, 3)
        val dialogBg = NinePatchDrawable(boxPatch)

        val fightBtnStyle = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(Assets.btnFightTex))
            down = TextureRegionDrawable(TextureRegion(Assets.btnFightDownTex))
        }
        val mercyBtnStyle = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(Assets.btnMercyTex))
            down = TextureRegionDrawable(TextureRegion(Assets.btnMercyDownTex))
        }

        statusLabel = Label("* ${enemy.name} blocks the way!", whiteStyle).apply {
            setAlignment(Align.center)
        }

        playerHpLabel = Label("YOU ${player.hp}/${player.maxHp}", greenStyle)
        val playerImage = Image(Assets.playerTex).apply { setScaling(Scaling.fit) }

        val leftTeamTable = Table().apply {
            add(playerHpLabel).padBottom(2f).row()
            add(playerImage).size(24f, 24f).row()
            for (ally in allies) {
                val allyImg = Image(ally.portrait ?: Assets.npcTex).apply { setScaling(Scaling.fit) }
                add(allyImg).size(20f, 20f).padTop(3f).row()
            }
        }

        enemyHpLabel = Label("${enemy.name.uppercase()} ${enemy.hp}/${enemy.maxHp}", redStyle)
        val enemyImage = Image(Assets.enemyTex).apply { setScaling(Scaling.fit) }

        val rightEnemyTable = Table().apply {
            add(enemyHpLabel).padBottom(2f).row()
            add(enemyImage).size(28f, 28f)
        }

        val arenaTable = Table().apply {
            add(leftTeamTable).expandX().left().padLeft(20f)
            add(rightEnemyTable).expandX().right().padRight(20f)
        }

        val fightBtn = ImageButton(fightBtnStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (state == BattleState.PLAYER_TURN) startAttackMinigame()
                }
            })
        }

        val mercyBtn = ImageButton(mercyBtnStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (state == BattleState.PLAYER_TURN) onPlayerSpare()
                }
            })
        }

        buttonDialogBox = Table().apply {
            background = dialogBg
            pad(4f)
            add(fightBtn).size(64f, 16f).padRight(10f)
            add(mercyBtn).size(64f, 16f)
        }

        val rootTable = Table().apply {
            setFillParent(true)
            pad(4f)
            add(statusLabel).top().padTop(2f).row()
            add(arenaTable).expand().fill().row()
            add(buttonDialogBox).fillX()
        }

        stage.addActor(rootTable)
    }

    private fun startAttackMinigame() {
        state = BattleState.PLAYER_MINIGAME
        buttonDialogBox.isVisible = false
        statusLabel.setText("* Trace the pattern!")

        val playerPatterns = previousScreen.world.player.attackPatterns
        val chosenPattern = playerPatterns.random()

        activeMinigame = PatternGridMinigame(
            targetPattern = chosenPattern,
            centerX = GameConfig.WIDTH / 2f,
            centerY = GameConfig.HEIGHT / 2f + 4f,
            boxSize = 64f,
            maxTime = 4.0f
        )
    }

    private fun finishAttackMinigame(accuracy: Float) {
        activeMinigame = null
        val maxDamage = 15
        val damage = (maxDamage * accuracy).roundToInt()
        val percent = (accuracy * 100).roundToInt()

        enemy.hp = (enemy.hp - damage).coerceAtLeast(0)
        updateHpText()

        if (enemy.hp <= 0) {
            state = BattleState.VICTORY
            statusLabel.setText("* $percent% match! ${enemy.name} defeated.")
            finishBattleAfterDelay(victory = true)
        } else {
            val msg = if (damage > 0) "* $percent% match! Dealt $damage DMG!" else "* Missed! 0 DMG!"
            statusLabel.setText(msg)
            startEnemyTurn()
        }
    }

    private fun onPlayerSpare() {
        if (enemy.hp <= enemy.maxHp / 2) {
            state = BattleState.VICTORY
            statusLabel.setText("* You spared ${enemy.name}!")
            buttonDialogBox.isVisible = false
            finishBattleAfterDelay(victory = true)
        } else {
            statusLabel.setText("* ${enemy.name} won't accept mercy!")
            startEnemyTurn()
        }
    }

    private fun startEnemyTurn() {
        state = BattleState.ENEMY_TURN
        buttonDialogBox.isVisible = false
        val player = previousScreen.world.player

        Timer.schedule(object : Timer.Task() {
            override fun run() {
                player.hp = (player.hp - enemy.attack).coerceAtLeast(0)
                updateHpText()

                if (player.hp <= 0) {
                    state = BattleState.DEFEAT
                    statusLabel.setText("* Game Over...")
                    finishBattleAfterDelay(victory = false)
                } else {
                    statusLabel.setText("* ${enemy.name} hits for ${enemy.attack} DMG! Your turn.")
                    state = BattleState.PLAYER_TURN
                    buttonDialogBox.isVisible = true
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
                    game.setScreen(MainMenuScreen(game))
                }
                dispose()
            }
        }, 1.5f)
    }

    private fun updateHpText() {
        val player = previousScreen.world.player
        playerHpLabel.setText("YOU ${player.hp}/${player.maxHp}")
        enemyHpLabel.setText("${enemy.name.uppercase()} ${enemy.hp}/${enemy.maxHp}")
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.04f, 0.03f, 0.06f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        stage.act(delta)
        stage.draw()

        // Если активна мини-игра атаки — обновляем и рисуем её поверх арены
        val minigame = activeMinigame
        if (state == BattleState.PLAYER_MINIGAME && minigame != null) {
            val isTouched = Gdx.input.isTouched
            if (isTouched) {
                touchPoint.set(Gdx.input.x.toFloat(), Gdx.input.y.toFloat())
                stage.viewport.unproject(touchPoint) // Переводим экранные пиксели в координаты 224x126
            }

            minigame.update(delta, isTouched, touchPoint)

            shapeRenderer.projectionMatrix = stage.camera.combined
            minigame.render(shapeRenderer)

            if (minigame.isFinished) {
                finishAttackMinigame(minigame.calculateAccuracy())
            }
        }
    }

    override fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        stage.dispose()
        shapeRenderer.dispose()
        font.dispose()
    }
}
