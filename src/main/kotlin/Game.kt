// Generic constants. May be modified by programmer.
const val ROWS = 6  // Number of rows in board (1..N)
const val COLUMNS = 7  // Number of columns in board (1..N)
const val IN_LINE = 4  // Discs in line to win (1..N)

const val START_ROW = -1 // Top row outside the grid.
const val START_COLUMNS = 0  //Grid first columns.

const val MOVE_SIZE = 1  //Move size.
const val COMPLETE_GRID = ROWS*COLUMNS  // Grid size.


//Represents the game action.
enum class Action { LEFT, RIGHT, DROP, NEXT_GAME, UNDO }
// Represents the game state.
enum class GameState {WIN_YELLOW, WIN_RED, DRAW, FALLING,PLACING}
//Represents the game directions.
enum class Direction {LEFT, RIGHT, DOWN}

//Game score.
data class Score(
    val redScore: Int,  //Red player score.
    val yellowScore: Int //Yellow player score.
)

//Disc Position.
data class Position(
    val row: Int, // START_ROW or 0..<ROWS
    val column: Int // 0..<COLUMNS
)


//Represents all information of game.
data class Connect4(
    val fixed: List<Disc>,  //Discs already played.
    val falling: Disc,  //Disc to play.
    val state: GameState,  //Represents the different states of the game.
    val player : Player,  //Represents the players.
    val score : Score, //Represents the game score.
    val previousGames: Connect4?
)


//Create a new game.
fun createGame(start: Player): Connect4 =
    Connect4(fixed = emptyList(), falling = Disc(start), state = GameState.PLACING, player = Player.RED, score = Score(redScore = 0, yellowScore = 0), previousGames = null)


//Return the new game after the [action]
fun Connect4.doAction(action: Action?): Connect4 =
     when {
         action == Action.LEFT && state == GameState.PLACING ->
             copy(falling = falling.moveDisc(Direction.LEFT), previousGames = this)
         //Move the disc to the left
         action == Action.RIGHT && state == GameState.PLACING ->
             copy(falling = falling.moveDisc(Direction.RIGHT), previousGames = this)
         //Move the disc to the right
         action == Action.DROP && state == GameState.PLACING ->
             copy(state = GameState.FALLING, previousGames = this)
         //Transition to the falling state
         action == Action.NEXT_GAME -> {
             //Start a new game based on the previous outcome
             val nextPlayer = when (state) {
                 GameState.WIN_YELLOW -> Player.RED
                 GameState.WIN_RED -> Player.YELLOW
                 GameState.DRAW -> player.next()
                 else -> null
             }
             if (nextPlayer != null)
                 Connect4(emptyList(), Disc(nextPlayer), GameState.PLACING, nextPlayer, score, previousGames)
             else this
         }

         action == Action.UNDO -> {
             if (this.previousGames == null) {
                 this
             } else{
                 previousGames.copy(previousGames = null)
             }
         }
        else -> this
    }


//Returns the new game after one step of fall (if falling)
fun Connect4.fallDisc(): Connect4{ println(state)
    return if (this.state == GameState.FALLING){
        //Determine the final row where the falling disc will land
        val finalRow = (this.fixed.filter { it.pos.column == this.falling.pos.column}.minByOrNull { it.pos.row }?.pos?.row?.minus(1))
            ?: (ROWS - 1)
        if (finalRow == START_ROW){
            //If the final row is the starting row, transition back to the PLACING state
            return Connect4(fixed,falling,GameState.PLACING,player,score, this.previousGames)
        }
        val nextDisc = falling.moveDisc(Direction.DOWN)
        if (nextDisc.pos.row == finalRow){
            if(this.fixed.size == COMPLETE_GRID - 1){
                //If the grid is full, it's a draw
                return Connect4(this.fixed, nextDisc, GameState.DRAW, this.player,score, this.previousGames)
            }
            val game = Connect4(fixed + nextDisc, Disc(this.player.next()), GameState.PLACING, this.player.next(),score,this.previousGames)
            val winner = game.checkWinner()  //Check if there's a winner
            if (winner != null){
                //Update game state based on the winner
                return when(winner){
                    Player.RED -> game.copy(state = GameState.WIN_RED, score = Score(this.score.redScore + 1, this.score.yellowScore))
                    Player.YELLOW -> game.copy(state = GameState.WIN_YELLOW, score = Score(this.score.redScore, this.score.yellowScore + 1))
                }
            }
            return game
        }
        return Connect4(fixed,nextDisc, state,player, score, this.previousGames)
    } else this
}

val directions = listOf(
    Position(1,0),   //Vertical
    Position(0,1),   //Horizontal
    Position(1,1),   //Diagonal \
    Position(1,-1)   // Diagonal /
)

//Checks the possible directions (vertical, horizontal, diagonal and flipped diagonal) to find a sequence of four discs from the same player on the grid.
fun Connect4.checkWinner(): Player?{
    for (dir in directions){
        val dRow = dir.row
        val dCol = dir.column
        val positions = fixed.map{it.pos}
        for((row, col) in positions){
            val color = getPlayerAtPosition(row,col) ?: continue

            for (i in 1 until IN_LINE){
                val newRow = row + i * dRow
                val newCol = col + i * dCol

                if (!isValidPosition(newRow,newCol)) break

                val nextColor = getPlayerAtPosition(newRow, newCol)
                if (nextColor == null || nextColor != color) break
                if (i == IN_LINE - 1) return color
            }
        }
    }
    return null
}


//Retrieves the player (color) of the disc at the specified position on the grid.
fun Connect4.getPlayerAtPosition(row: Int,column: Int): Player?{
    val disc = fixed.find { it.pos.row == row && it.pos.column == column }
    return disc?.player
}

//Checks whether a given position is within the grid limits.
fun isValidPosition(row: Int, column: Int): Boolean{
    return row in 0 until ROWS && column in 0 until COLUMNS
}


fun Connect4.computerPlay(): Connect4 {
    return if (this.player == Player.YELLOW && this.state == GameState.PLACING) {
        val possibleColumns = mutableListOf<Int>()
        for (col in 0 until COLUMNS) {
            val column = this.fixed.filter { it.pos.column == col }
            if (column.size < ROWS) {
                possibleColumns.add(col)
            }
        }
        val chosenCol = possibleColumns.random()
        return Connect4(fixed, Disc(Player.YELLOW, Position(START_ROW, chosenCol)), GameState.FALLING, player,score,previousGames)
    } else this
}



