import pt.isel.canvas.*

private const val FRAME_TIME = 100 // in milliseconds, falling time

fun main() {
    onStart {
        val arena = createCanvas()
        var game = createGame(start = Player.RED) // The only var of program
        arena.onKeyPressed { key ->
            game = game.doAction(key.code.toAction()) // Perform action key
        }
        arena.onTimeProgress(FRAME_TIME) {
            arena.erase()
            game = game.fallDisc()
            game = game.computerPlay()
            // One step of falling disc for each FRAME_TIME
            arena.drawGame(game) // Show the game for each FRAME_TIME
        }
    }
    onFinish { }
}

private const val SPACE_CODE = 32
private const val UNDO_CODE = 85

/**
 * Converts a key code to the game action.
 */
private fun Int.toAction(): Action? =
    when(this) {
        LEFT_CODE ->  Action.LEFT
        RIGHT_CODE -> Action.RIGHT
        DOWN_CODE ->  Action.DROP
        SPACE_CODE -> Action.NEXT_GAME
        UNDO_CODE -> Action.UNDO
        else -> null // No action
    }
