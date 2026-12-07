package cristalize.world

import com.badlogic.gdx.graphics.g2d.SpriteBatch
import cristalize.utils.Assets
import cristalize.utils.GameConfig

class GameWorld {

    val player = Player(
        x = GameConfig.WIDTH / 2f,
        y = GameConfig.HEIGHT / 2f
    )

    val walls = listOf(
        Wall(0f, 0f, GameConfig.MAP_WIDTH, 10f),
        Wall(0f, GameConfig.MAP_HEIGHT - 10f, GameConfig.MAP_WIDTH, 10f),
        Wall(0f, 0f, 10f, GameConfig.MAP_HEIGHT),
        Wall(GameConfig.MAP_WIDTH - 10f, 0f, 10f, GameConfig.MAP_HEIGHT),
        Wall(80f, 60f, 16f, 60f),
        Wall(210f, 90f, 50f, 16f),
        Wall(400f, 200f, 80f, 20f)
    )

    val enemies = mutableListOf(
        Enemy("Slime", 250f, 140f, hp = 20, maxHp = 20, attack = 4),
        Enemy("Skeleton", 450f, 250f, hp = 40, maxHp = 40, attack = 7)
    )

    val npcs = listOf(
        Npc(
            name = "Guide",
            x = 150f,
            y = 120f,
            greeting = "Hello! Watch out for red monsters.",
            talkResponse = "You can SPARE them when their HP is low!"
        ),
        Npc(
            name = "Villager",
            x = 340f,
            y = 220f,
            greeting = "Nice day in the ruins, isn't it?",
            talkResponse = "Stay determined on your journey!"
        )
    )


    fun update(delta: Float, dirX: Float, dirY: Float) {
        player.update(delta, dirX, dirY, walls)

        for (npc in npcs) {
            npc.update(delta)
        }
    }

    fun checkEnemyCollision(): Enemy? {
        for (enemy in enemies) {
            if (player.bounds.overlaps(enemy.bounds)) {
                return enemy
            }
        }
        return null
    }

    fun checkNpcCollision(): Npc? {
        for (npc in npcs) {
            if (npc.talkCooldown <= 0f && player.bounds.overlaps(npc.bounds)) {
                return npc
            }
        }
        return null
    }

    fun render(batch: SpriteBatch) {
        batch.begin()

        for (wall in walls) {
            wall.render(batch, Assets.wallTex)
        }
        for (npc in npcs) {
            npc.render(batch, Assets.npcTex)
        }
        for (enemy in enemies) {
            enemy.render(batch, Assets.enemyTex)
        }
        player.render(batch, Assets.playerTex)

        batch.end()
    }

}
