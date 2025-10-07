//Represents each Disc (Player & Position)
data class Disc(
    val player: Player,
    val pos: Position = Position(START_ROW,COLUMNS/2)
)

//Moves the Disc in the possible direction (left, right, down).
fun Disc.moveDisc(direction: Direction): Disc{
    val pos = when(direction){
        Direction.LEFT -> Position(pos.row,pos.column - MOVE_SIZE)
        Direction.RIGHT -> Position(pos.row, pos.column + MOVE_SIZE)
        Direction.DOWN -> Position(pos.row + MOVE_SIZE, pos.column)
    }
    if (pos.row !in START_ROW until ROWS || pos.column !in START_COLUMNS until COLUMNS) {
        return this
    }
    return Disc(player,pos)  //Return a new disc with the updated position.
}
