class Grid<E>(
    val grid: MutableList<MutableList<E>>
) : Iterable<E> {
    val width: Int
        get() = grid.size

    val rowIndices: IntRange
        get() = IntRange(0, width - 1)

    val height: Int
        get() = grid[0].size
    
    val colIndices: IntRange
        get() = IntRange(0, height - 1)
    
    val coordinates: List<GridCoordinate>
        get() = rowIndices.map { rowIndex ->
            colIndices.map { colIndex ->
                GridCoordinate(rowIndex, colIndex)
            }
        }.flatten()
    
    operator fun get(coordinate: GridCoordinate): E = grid[coordinate.row][coordinate.col]
    operator fun get(rowIndex: Int, colIndex: Int): E = grid[rowIndex][colIndex]
    
    operator fun set(coordinate: GridCoordinate, value: E) {
        grid[coordinate.row][coordinate.col] = value
    }

    fun isInBounds(coordinate: GridCoordinate): Boolean {
        return coordinate.row in 0..< width && coordinate.col in 0..< height
    }

    fun getCardinalNeighbors(
        coordinate: GridCoordinate,
        filterOutOfBounds: Boolean = true
    ): List<GridCoordinate> {
        return if (filterOutOfBounds) coordinate.getCardinalNeighbors()
            .filter { c -> isInBounds(c) }
        else coordinate.getCardinalNeighbors()
    }

    fun getOrdinalNeighbors(coordinate: GridCoordinate): List<GridCoordinate> {
        return coordinate.getOrdinalNeighbors()
            .filter { c -> isInBounds(c) }
    }

    fun copy(): Grid<E> {
        return Grid(grid.map{it.toMutableList()}.toMutableList())
    }

    override fun iterator(): Iterator<E> {
        return grid.flatten().iterator()
    }

    override fun toString(): String {
        return grid.joinToString("\n") { row -> row.joinToString("") }
    }
}