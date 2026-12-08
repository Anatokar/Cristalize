
package cristalize

import com.badlogic.gdx.Game
import cristalize.screens.MainMenuScreen
import cristalize.utils.Assets

class MyGame : Game() {

    override fun create() {
        Assets.load()
        setScreen(MainMenuScreen(this))
    }

    override fun dispose() {
        screen?.dispose()
        Assets.dispose()
        super.dispose()
    }
}
