
package cristalize

import com.badlogic.gdx.Game
import cristalize.screens.GameScreen
import cristalize.utils.Assets

class MyGame : Game() {

    override fun create() {
        setScreen(GameScreen(this))
        Assets.load()
    }

    override fun dispose() {
        screen?.dispose()
        Assets.dispose()
        super.dispose()
    }
}
