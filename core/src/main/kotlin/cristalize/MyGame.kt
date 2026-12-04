
package cristalize

import com.badlogic.gdx.Game
import cristalize.screens.GameScreen

class MyGame : Game() {

    override fun create() {
        setScreen(GameScreen(this))
    }

    override fun dispose() {
        screen?.dispose()
        super.dispose()
    }
}
