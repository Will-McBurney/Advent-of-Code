import kotlin.math.abs

data class GridCoordinate(
    val row: Int,
    val col: Int
) {
    fun move(direction: CardinalDirection): GridCoordinate {
        return GridCoordinate(row + direction.dRow, col + direction.dCol)
    }

    fun move(direction: OrdinalDirection): GridCoordinate {
        return GridCoordinate(row + direction.dRow, col + direction.dCol)
    }
    
    fun move(dRow: Int, dCol: Int): GridCoordinate {
        return GridCoordinate(this.row + dRow, this.col + dCol)
    }

    fun getCardinalNeighbors(): List<GridCoordinate> {
        return CardinalDirection.entries.map { d -> this.move(d) }
    }

    fun getOrdinalNeighbors(): List<GridCoordinate> {
        return OrdinalDirection.entries.map { d -> this.move(d) }
    }

    fun manhattanDistanceTo(other: GridCoordinate) = abs(row - other.row) + abs(col - other.col)
}
