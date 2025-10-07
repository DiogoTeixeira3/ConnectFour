import pt.isel.canvas.*

// Dimensions in pixels
const val CELL_SIDE = 64 // Side of each cell of grid
const val GRID_SPACE = 8 // Space between cells
const val STATUS_BAR_HEIGHT = 32  // Height of status bar with the score
const val DISC_RADIUS = CELL_SIDE/2  // Radius of each disc
const val GRAY = 0xFF646464.toInt()
/**
 * Creates a canvas with the dimensions of the arena.
 */
fun createCanvas() = Canvas(
    width = (CELL_SIDE+GRID_SPACE) * COLUMNS + GRID_SPACE,
    height = (CELL_SIDE+GRID_SPACE) * ROWS + GRID_SPACE + CELL_SIDE + STATUS_BAR_HEIGHT
)

/**
 * Draws the entire arena of game
 */
fun Canvas.drawGame(g: Connect4){
    //Draw the score bar
    drawRect(0, height - STATUS_BAR_HEIGHT, width, STATUS_BAR_HEIGHT, GRAY)
    //Draw the game board area
    drawRect(0, CELL_SIDE, width, height - CELL_SIDE - STATUS_BAR_HEIGHT, BLUE)
    //Draw the empty circles on the grid
    repeat(ROWS) { row ->
        repeat(COLUMNS) { col ->
            drawDisc(Position(row, col), WHITE)
        }
    }
    //Draw fixed discs (already placed on the grid)
    g.fixed.forEach{drawDisc(it.pos,it.player.toColour())}
    //Draw the falling disc
    drawDisc(g.falling.pos, g.player.toColour())
    //Display winner message
    if (g.state == GameState.WIN_RED || g.state == GameState.WIN_YELLOW){
        drawRect(0,0,width,64, WHITE)
        drawText(0,55,"${if (g.state == GameState.WIN_RED)"Red" else "Yellow"} won, press space")
    }
    //Display draw message
    if (g.state == GameState.DRAW){
        drawRect(0,0,width,64, WHITE)
        drawText(0,55,"Draw game, press space")
    }
    //Display scores
    drawText(width/2 - 32, height - 3, "${g.score.redScore}", RED)
    drawText(width/2, height - 3, "-", WHITE)
    drawText(width/2 + 26, height - 3, "${g.score.yellowScore}", YELLOW)
}

/**
 * Draws one disc in grid [position] with the [color]
 */
private fun Canvas.drawDisc(position: Position, color: Int) {
    drawCircle(
        xCenter = position.column * (CELL_SIDE + GRID_SPACE) + GRID_SPACE + DISC_RADIUS,
        yCenter = (position.row+1) * (CELL_SIDE + GRID_SPACE) + DISC_RADIUS,
        radius = DISC_RADIUS,
        color = color
    )
}