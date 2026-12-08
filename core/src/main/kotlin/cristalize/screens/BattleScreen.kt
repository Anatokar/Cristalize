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
import com.badlogic.gdx.utils.Timer
import com.badlogic.gdx.utils.viewport.FitViewport
import cristalize.utils.Assets
import cristalize.utils.GameConfig
import cristalize.world.Enemy
import cristalize.world.Npc

class BattleScreen(
    private val game: Game,
    private val previousScreen: GameScreen,
    private val enemy: Enemy,
    private val allies: List<Npc> = emptyList() // Опциональный список союзников в бою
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
    private val font = BitmapFont().apply {
        data.setScale(0.5f)
    }

    private lateinit var statusLabel: Label
    private lateinit var playerHpLabel: Label
    private lateinit var enemyHpLabel: Label
    private lateinit var buttonDialogBox: Table

    override fun show() {
        Gdx.input.inputProcessor = stage
        setupUI()
    }

    private fun setupUI() {
        val whiteStyle = Label.LabelStyle(font, Color.WHITE)
        val greenStyle = Label.LabelStyle(font, Color(0.35f, 0.95f, 0.45f, 1f))
        val redStyle = Label.LabelStyle(font, Color(1f, 0.35f, 0.35f, 1f))

        // Общая рамка dialog_box для нижней панели кнопок
        val boxPatch = NinePatch(Assets.dialogBoxTex, 3, 3, 3, 3)
        val dialogBg = NinePatchDrawable(boxPatch)

        // Текстурные кнопки FIGHT и MERCY
        val fightBtnStyle = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(Assets.btnFightTex))
            down = TextureRegionDrawable(TextureRegion(Assets.btnFightDownTex))
        }
        val mercyBtnStyle = ImageButton.ImageButtonStyle().apply {
            up = TextureRegionDrawable(TextureRegion(Assets.btnMercyTex))
            down = TextureRegionDrawable(TextureRegion(Assets.btnMercyDownTex))
        }

        // 1. Верхняя строка: лог / статус текущего хода
        statusLabel = Label("* ${enemy.name} blocks the way!", whiteStyle).apply {
            setAlignment(Align.center)
        }

        // 2. Левая сторона арены: Игрок + союзники (если есть)
        playerHpLabel = Label("YOU $playerHp/$playerMaxHp", greenStyle)
        val playerImage = Image(Assets.playerTex).apply {
            setScaling(Scaling.fit)
        }

        val leftTeamTable = Table().apply {
            add(playerHpLabel).padBottom(2f).row()
            add(playerImage).size(24f, 24f).row()

            // Если в отряде есть союзники, рисуем их ниже/рядом с игроком
            for (ally in allies) {
                val allyImg = Image(ally.portrait ?: Assets.npcTex).apply {
                    setScaling(Scaling.fit)
                }
                add(allyImg).size(20f, 20f).padTop(3f).row()
            }
        }

        // 3. Правая сторона арены: Враг
        enemyHpLabel = Label("${enemy.name.uppercase()} ${enemy.hp}/${enemy.maxHp}", redStyle)
        val enemyImage = Image(Assets.enemyTex).apply {
            setScaling(Scaling.fit)
        }

        val rightEnemyTable = Table().apply {
            add(enemyHpLabel).padBottom(2f).row()
            add(enemyImage).size(28f, 28f)
        }

        // Центральная арена (слева команда, справа враг)
        val arenaTable = Table().apply {
            add(leftTeamTable).expandX().left().padLeft(24f)
            add(rightEnemyTable).expandX().right().padRight(24f)
        }

        // 4. Нижний блок: рамка dialog_box с кнопками действий
        val fightBtn = ImageButton(fightBtnStyle).apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (state == BattleState.PLAYER_TURN) onPlayerAttack()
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

        // Собираем экран вертикально
        val rootTable = Table().apply {
            setFillParent(true)
            pad(4f)
            add(statusLabel).top().padTop(2f).row()
            add(arenaTable).expand().fill().row()
            add(buttonDialogBox).fillX()
        }

        stage.addActor(rootTable)
    }

    private fun onPlayerAttack() {
        val damage = 10
        enemy.hp = (enemy.hp - damage).coerceAtLeast(0)
        updateHpText()

        if (enemy.hp <= 0) {
            state = BattleState.VICTORY
            statusLabel.setText("* Victory! ${enemy.name} defeated.")
            buttonDialogBox.isVisible = false
            finishBattleAfterDelay(victory = true)
        } else {
            statusLabel.setText("* You dealt $damage DMG!")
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

        Timer.schedule(object : Timer.Task() {
            override fun run() {
                playerHp = (playerHp - enemy.attack).coerceAtLeast(0)
                updateHpText()

                if (playerHp <= 0) {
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
                    game.setScreen(GameScreen(game))
                }
                dispose()
            }
        }, 1.5f)
    }

    private fun updateHpText() {
        playerHpLabel.setText("YOU $playerHp/$playerMaxHp")
        enemyHpLabel.setText("${enemy.name.uppercase()} ${enemy.hp}/${enemy.maxHp}")
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.04f, 0.03f, 0.06f, 1f)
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
