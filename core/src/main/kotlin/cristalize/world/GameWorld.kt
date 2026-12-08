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
        // Внешние стены толщиной ровно 1 тайл (16f)
        Wall(0f, 0f, GameConfig.MAP_WIDTH, 16f), // Низ
        Wall(0f, GameConfig.MAP_HEIGHT - 16f, GameConfig.MAP_WIDTH, 16f), // Верх
        Wall(0f, 0f, 16f, GameConfig.MAP_HEIGHT), // Лево
        Wall(GameConfig.MAP_WIDTH - 16f, 0f, 16f, GameConfig.MAP_HEIGHT), // Право

        // Препятствия внутри (размеры и координаты кратны 16)
        Wall(80f, 64f, 16f, 64f),    // Колонна 1x4 тайла
        Wall(192f, 96f, 48f, 16f),   // Стена 3x1 тайла
        Wall(320f, 176f, 80f, 32f)   // Блок 5x2 тайла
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

    val savePoints = listOf(
        SavePoint("Crystal Ruins", 112f, 112f)
    )

    fun update(delta: Float, dirX: Float, dirY: Float) {
        player.update(delta, dirX, dirY, walls)

        for (npc in npcs) {
            npc.update(delta)
        }

        for (sp in savePoints) {
            sp.update(delta)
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

    fun checkSavePointCollision(): SavePoint? {
        for (sp in savePoints) {
            if (sp.cooldown <= 0f && player.bounds.overlaps(sp.bounds)) {
                return sp
            }
        }
        return null
    }

    fun render(batch: SpriteBatch) {
        batch.begin()

        renderFloor(batch)

        for (wall in walls) {
            wall.render(batch, Assets.wallTex)
        }
        for (npc in npcs) {
            npc.render(batch, Assets.npcTex)
        }
        for (enemy in enemies) {
            enemy.render(batch, Assets.enemyTex)
        }
        for (sp in savePoints) {
            sp.render(batch, Assets.savePointTex)
        }
        player.render(batch, Assets.playerTex)

        batch.end()
    }

    private fun renderFloor(batch: SpriteBatch) {
        val tileSize = GameConfig.TILE_SIZE
        var x = 0f
        while (x < GameConfig.MAP_WIDTH) {
            var y = 0f
            while (y < GameConfig.MAP_HEIGHT) {
                batch.draw(Assets.floorTex, x, y, tileSize, tileSize)
                y += tileSize
            }
            x += tileSize
        }
    }
}
