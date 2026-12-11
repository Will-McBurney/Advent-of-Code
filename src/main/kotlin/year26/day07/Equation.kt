package year26.day07

data class Equation(
    val idMultipliers: Map<String, Int>,
    val row: Int,
    val column: Int
)

fun locationToEquation(location: Location):Equation {
    return when(location) {
        is RawLocation -> Equation(
            mapOf(location.id to 1),
            location.coordinate.row,
            location.coordinate.col
        )
        is RelativeLocation -> Equation(
            mapOf(location.id to 1, location.dependency to -1),
            location.dRow,
            location.dCol
        )
        is BetweenLocation -> Equation(
            mapOf(location.id to 2, location.a to -1, location.b to -1),
            0,
            0
        )
        else -> {throw IllegalArgumentException() }
    }
}