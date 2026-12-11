package year26.day07

import GridCoordinate
import kotlin.math.abs

class Matrix(
    val grid: Array<DoubleArray>,
    val rowResults: DoubleArray,
    val columnResults: DoubleArray,
    val idIndices: Map<String, Int>
) {
    init {
        require(grid.size == rowResults.size && grid.size == columnResults.size)
    }
    
    private var gaussPerformed: Boolean = false
    
    override fun toString(): String =
        """
        |Matrix
        |
        |${idsToString(idIndices)}
        |${gridToString(grid)}
        |
        |rowResults=${rowResults.contentToString()}
        |columnResults=${columnResults.contentToString()}
        """.trimMargin()
    
    fun gaussElimination() {
        var i = 0
        var currentRow = i
        val pivotIndices = mutableListOf<Int>()
        // forward elimination
        while (i < grid.size) {
            val maxRow = (currentRow..grid.lastIndex).maxBy {j -> abs(grid[j][i]) }
            if (grid[maxRow][i] == 0.0) {
                i++
                continue
            }
            swapRow(currentRow, maxRow)
            for (row in (currentRow + 1)..grid.lastIndex) {
                val ratio = grid[row][i] / grid[currentRow][i]
                if (ratio == 0.0) continue
                for (column in i ..grid.lastIndex) {
                    grid[row][column] -= grid[currentRow][column] * ratio
                }
                rowResults[row] -= rowResults[currentRow] * ratio
                columnResults[row] -= columnResults[currentRow] * ratio
            }
            val ratio = 1.0 / grid[currentRow][i]
            for (column in (i..grid.lastIndex)) {
                grid[currentRow][column] *= ratio
            }
            rowResults[currentRow] *= ratio
            columnResults[currentRow] *= ratio
            pivotIndices.add(i)
            i++
            currentRow++
        }
        
        // backSubstitution
        var pivotRow = 0
        pivotIndices.forEach { pivotColumn ->
            for (row in 0..< pivotRow) {
                val ratio = grid[row][pivotColumn] / grid[pivotRow][pivotColumn]
                for (column in pivotColumn ..< grid.size) {
                    grid[row][column] -= grid[pivotRow][column] * ratio
                }
                rowResults[row] -= rowResults[pivotRow] * ratio
                columnResults[row] -= columnResults[pivotRow] * ratio
            }
            pivotRow++
        }
        gaussPerformed = true
        
        // check 0 rows to ensure validity
        for (row in grid.lastIndex downTo 0) {
            if (grid[row].any { it != 0.0 }) break
            require(rowResults[row] == 0.0) {"Error: Invalid state - row $row is all zeros, but row solution is non-zero - ${rowResults[row]}"}
            require(columnResults[row] == 0.0) {"Error: Invalid state - row $row is all zeros, but column solution is non-zero - ${columnResults[row]}"}
        }
    }
    
    /**
     * Call **after** doing gaussian elimination only!
     */
    fun getCoordinate(id: String): GridCoordinate {
        require(gaussPerformed) {"Error: Perform gaussian elimination first"}
        val idIndex = idIndices[id]!!
        var currentRow = 0
        repeat(idIndex) { i ->
            if (grid[currentRow][i] > 0) currentRow++
        }
        val zeroCount = grid[currentRow].count { it == 0.0 }
        check (zeroCount != grid.size) {"Id: $id Index: $idIndex Row: $currentRow - Error - Empty row (all values 0) - infinite solutions!"}
        check (zeroCount == grid.size - 1) {"Id: $id Index: $idIndex Row: $currentRow - Error: row has more than 1 non-zero value - infinite solutions! - \n" +
            "\tRow contents: ${grid[currentRow].contentToString()}"}
        return GridCoordinate(rowResults[currentRow].toInt(), columnResults[currentRow].toInt())
    }
    
    fun swapRow(a: Int, b: Int) {
        require(a in grid.indices && b in grid.indices)
        //swap grid rows
        for (i in grid.indices) {
            val temp = grid[a][i]
            grid[a][i] = grid[b][i]
            grid[b][i] = temp
        }
        //swap row results
        var temp = rowResults[a]
        rowResults[a] = rowResults[b]
        rowResults[b] = temp
        
        // swap column results
        temp = columnResults[a]
        columnResults[a] = columnResults[b]
        columnResults[b] = temp
    }
}

fun gridToString(grid: Array<DoubleArray>):String =
    grid.joinToString("\n") { row ->
        row.map{ String.format("%.2f", it)}.joinToString(",", prefix = "[", postfix = "]")
    }

fun locationsToMatrix(locations: List<Location>): Matrix {
    val locationIds = getAllLocationIds(locations)
    val equations = locations.map { locationToEquation(it) }
    val grid = Array(locationIds.size){ DoubleArray(locationIds.size) }
    val rowResults = DoubleArray(locationIds.size)
    val columnResults = DoubleArray(locationIds.size)
    equations.forEachIndexed { i, eq ->
        eq.idMultipliers.forEach { (k, v) ->
            grid[i][locationIds[k]!!] = v.toDouble()
        }
        rowResults[i] = eq.row.toDouble()
        columnResults[i] = eq.column.toDouble()
    }
    return Matrix(grid, rowResults, columnResults, locationIds)
}

fun getAllLocationIds(locations: List<Location>): Map<String, Int> {
    return locations.flatMap { location ->
        when (location) {
            is RawLocation -> listOf(location.id)
            is RelativeLocation -> listOf(location.id, location.dependency)
            is BetweenLocation -> listOf(location.id, location.a, location.b)
            else -> listOf()
        }
    }.distinct()
        .mapIndexed { index, string -> string to index }
        .toMap()
}

fun idsToString(idIndices: Map<String, Int>): String =
    idIndices.keys.sortedBy { k -> idIndices[k]}.joinToString(",")