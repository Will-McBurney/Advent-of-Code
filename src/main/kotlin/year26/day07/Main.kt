package year26.day07

import AoCResultPrinter
import GridCoordinate
import Reader
import java.io.FileWriter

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
    val graph = locations.associateBy { it.id }
    printer.endSetup()
    
    //Do Part 1
    val part1Result = getPart1Result(locations, graph)
    printer.endPart1()
    
    //Do Part 2
    val part2Result = getPart2Result(locations, graph)
    val fileWriter = FileWriter("output.txt")
    fileWriter.write(part2Result)
    fileWriter.close()
    printer.endPart2()
    
    //Display output
    printer.printResults(part1Result, part2Result)
}

interface Location {
    val id: String
    fun isResolvable(graph: Map<String, Location>): Boolean
    fun getCoordinate(graph: Map<String, Location>): GridCoordinate
}

data class RawLocation(
    override val id: String,
    val coordinate: GridCoordinate
): Location {
    override fun isResolvable(graph: Map<String, Location>): Boolean = true
    override fun getCoordinate(graph: Map<String, Location>): GridCoordinate = coordinate
}

data class RelativeLocation(
    override val id: String,
    val dependency: String,
    val dRow: Int,
    val dCol: Int
): Location {
    var isResolvable = false
    var resolvedCoordinate: GridCoordinate? = null
    override fun isResolvable(graph: Map<String, Location>): Boolean {
        if (isResolvable) return true
        if (graph[dependency] == null) return false
        if (graph[dependency]!!.isResolvable(graph) ) {
            isResolvable = true
        }
        return isResolvable
    }
    override fun getCoordinate(graph: Map<String, Location>): GridCoordinate {
        require(isResolvable(graph))
        if (resolvedCoordinate == null) {
            val dependencyCoordinate = graph[dependency]!!.getCoordinate(graph)
            resolvedCoordinate = GridCoordinate(
                dependencyCoordinate.row + dRow,
                dependencyCoordinate.col + dCol
            )
        }
        return resolvedCoordinate!!
    }
}

data class BetweenLocation(
    override val id: String,
    val a: String,
    val b: String,
): Location {
    var isResolvable = false
    var resolvedCoordinate: GridCoordinate? = null
    
    override fun isResolvable(graph: Map<String, Location>): Boolean {
        if (isResolvable) return true
        if (graph[a] == null || graph[b] == null) return false
        if (graph[a]!!.isResolvable(graph) && graph[b]!!.isResolvable(graph)) {
            isResolvable = true
        }
        return isResolvable
    }
    
    override fun getCoordinate(graph: Map<String, Location>): GridCoordinate {
        require(isResolvable(graph))
        if (resolvedCoordinate == null) {
            val aCoordinate = graph[a]!!.getCoordinate(graph)
            val bCoordinate = graph[b]!!.getCoordinate(graph)
            resolvedCoordinate = GridCoordinate(
                (aCoordinate.row + bCoordinate.row) / 2,
                (aCoordinate.col + bCoordinate.col) / 2
            )
        }
        return resolvedCoordinate!!
    }
}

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

fun getPart1Result(locations: List<Location>, graph: Map<String, Location>): String {
    val coordinate = getCoordinateByString(locations, graph, "SHOVEL")
    return "${coordinate.row},${coordinate.col}"
}

fun getPart2Result(locations: List<Location>, graph: Map<String, Location>): String {
    return ""
}

private fun getCoordinateByString(locations: List<Location>, graph: Map<String, Location>, target: String): GridCoordinate {
    val unResolved = locations.filterNot { it.isResolvable(graph) }.toMutableSet()
    while (!graph[target]!!.isResolvable(graph)) {
        unResolved.filter { it.isResolvable(graph) }
            .forEach { it.getCoordinate(graph) }
    }
    return graph[target]!!.getCoordinate(graph)
}
