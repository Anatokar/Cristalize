package cristalize.utils

import com.badlogic.gdx.Gdx
import cristalize.world.GameWorld

object SaveManager {
    private const val PREFS_NAME = "cristalize_save_data"

    fun hasSave(): Boolean {
        return Gdx.app.getPreferences(PREFS_NAME).getBoolean("has_save", false)
    }

    fun saveGame(world: GameWorld) {
        val prefs = Gdx.app.getPreferences(PREFS_NAME)
        prefs.putBoolean("has_save", true)
        prefs.putFloat("player_x", world.player.bounds.x)
        prefs.putFloat("player_y", world.player.bounds.y)
        prefs.putInteger("player_hp", world.player.hp)
        prefs.putInteger("player_max_hp", world.player.maxHp)

        // Сохраняем имена оставшихся живых врагов через запятую
        val aliveEnemies = world.enemies.joinToString(",") { it.name }
        prefs.putString("alive_enemies", aliveEnemies)

        prefs.flush() // Обязательно записываем на диск Android!
    }

    fun loadGame(world: GameWorld) {
        val prefs = Gdx.app.getPreferences(PREFS_NAME)
        if (!prefs.getBoolean("has_save", false)) return

        world.player.bounds.x = prefs.getFloat("player_x", world.player.bounds.x)
        world.player.bounds.y = prefs.getFloat("player_y", world.player.bounds.y)
        world.player.maxHp = prefs.getInteger("player_max_hp", 20)
        world.player.hp = prefs.getInteger("player_hp", world.player.maxHp)

        val aliveString = prefs.getString("alive_enemies", "")
        val aliveSet = if (aliveString.isEmpty()) emptySet() else aliveString.split(",").toSet()
        world.enemies.removeAll { it.name !in aliveSet }
    }

    fun clearSave() {
        val prefs = Gdx.app.getPreferences(PREFS_NAME)
        prefs.clear()
        prefs.flush()
    }
}
