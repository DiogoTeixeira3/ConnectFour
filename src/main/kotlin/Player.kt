import pt.isel.canvas.RED
import pt.isel.canvas.YELLOW

//Represents both types of players.
enum class Player{ RED, YELLOW }

//Returns the next player in the sequence.
fun Player.next(): Player {
    return when(this){
        Player.RED -> Player.YELLOW
        Player.YELLOW -> Player.RED
    }
}

//Converts the player to a color value.
//Return the color value associated with the player.
fun Player.toColour(): Int{
    return when(this){
        Player.RED -> RED
        Player.YELLOW -> YELLOW
    }
}
