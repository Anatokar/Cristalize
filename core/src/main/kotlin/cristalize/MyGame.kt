
package cristalize

import com.badlogic.gdx.Game
import cristalize.screens.MainMenuScreen
import cristalize.utils.Assets
import cristalize.utils.AudioManager
import cristalize.utils.SettingsManager

class MyGame : Game() {

    override fun create() {
        Assets.load()
        SettingsManager.load()
        AudioManager.load()
        setScreen(MainMenuScreen(this))
    }

    override fun dispose() {
        screen?.dispose()
        AudioManager.dispose()
        Assets.dispose()
        super.dispose()
    }
}
