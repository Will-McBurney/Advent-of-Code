package year26.day07

import AoCResultPrinter
import GridCoordinate
import Reader

const val year: Int = 26
const val day: Int = 7

fun main() {
    val printer = AoCResultPrinter(year, day)
    
    // Read file
    val inputFilename = "input.txt"
    val lines = Reader.getLines(year, day, inputFilename)
    printer.endFileRead()
    // Setup
    val locations = lines.map { lineToLocation(it) }
    
    val matrix = locationsToMatrix(locations)
    matrix.gaussElimination()
    printer.endSetup()
    
    //Do Part 1
    val part1Result = gridCoordinateToString(getPart1Result(matrix))
    printer.endPart1()
    
    //Do Part 2
    val part2Result = gridCoordinateToString(getPart2Result(matrix))
    printer.endPart2()
    
    //Display output
    printer.printResults(part1Result, part2Result)
}

interface Location {
    val id: String
    fun isResolvable(graph: Map<String, GridCoordinate>): Boolean
    fun getCoordinate(graph: Map<String, GridCoordinate>): GridCoordinate
}

data class RawLocation(
    override val id: String,
    val coordinate: GridCoordinate
): Location {
    override fun isResolvable(graph: Map<String, GridCoordinate>): Boolean = true
    override fun getCoordinate(graph: Map<String, GridCoordinate>): GridCoordinate = coordinate
}

data class RelativeLocation(
    override val id: String,
    val dependency: String,
    val dRow: Int,
    val dCol: Int
): Location {
    override fun isResolvable(graph: Map<String, GridCoordinate>): Boolean = graph[dependency] != null
    override fun getCoordinate(graph: Map<String, GridCoordinate>): GridCoordinate {
        require(graph[dependency] != null)
        return GridCoordinate(
            graph[dependency]!!.row + dRow,
            graph[dependency]!!.col + dCol
        )
    }
}

data class BetweenLocation(
    override val id: String,
    val a: String,
    val b: String,
): Location {
    override fun isResolvable(graph: Map<String, GridCoordinate>): Boolean =
        graph[a] != null && graph[b] != null
    
    override fun getCoordinate(graph: Map<String, GridCoordinate>): GridCoordinate {
        val aCoordinate = graph[a]!!
        val bCoordinate = graph[b]!!
        return GridCoordinate(
            (aCoordinate.row + bCoordinate.row) / 2,
            (aCoordinate.col + bCoordinate.col) / 2
        )
    }
}

fun gridCoordinateToString(coordinate: GridCoordinate): String =
    "${coordinate.row},${coordinate.col}"

fun lineToLocation(line: String): Location {
    val id = line.substringBefore(" ")
    if (line.contains("at")) {
        val coordinates = line.substringAfter(" at ").split(",").map { it.toInt() }
        return RawLocation(id, GridCoordinate(coordinates[0], coordinates[1]))
    } else if (line.contains("from")) {
        val dependency = line.substringAfter(" from ")
        val coordinates = line.substringAfter(" is ").substringBefore(" from ")
            .split(",")
            .map { it.toInt() }
        return RelativeLocation(id, dependency, coordinates[0], coordinates[1])
    } else if (line.contains("between")) {
        val a = line.substringAfter(" between ").substringBefore(" and ")
        val b = line.substringAfter(" and ")
        return BetweenLocation(id, a, b)
    }
    throw IllegalStateException("Bad line format - $line")
}

fun getPart1Result(matrix: Matrix): GridCoordinate {
    return matrix.getCoordinate("SHOVEL")
}

fun getPart2Result(matrix: Matrix): GridCoordinate {
    return matrix.getCoordinate("X") // note this crashes on sample input data
}
