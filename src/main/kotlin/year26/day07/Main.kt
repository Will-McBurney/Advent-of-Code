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
    val idCoordinates = getIdCoordinates(locations)
    printer.endSetup()
    
    //Do Part 1
    val part1Result = getPart1Result(idCoordinates)
    printer.endPart1()
    
    //Do Part 2
    val part2Result = getPart2Result(idCoordinates)
    printer.endPart2()
    
    //Display output
    printer.printResults(part1Result, part2Result)
}

fun getIdCoordinates(locations: List<Location>): Map<String, GridCoordinate> {
    val graph = mutableMapOf<String, GridCoordinate>()
    println(locations.map { it.id }.distinct().count())
    locations.filter { it.isResolvable(graph) }
        .forEach { graph[it.id] = it.getCoordinate(graph) }
    var previousGraphSize = 0
    while (previousGraphSize != graph.size) {
        println(graph.size)
        previousGraphSize = graph.size
        locations.filterNot {graph.containsKey(it.id)}
            .filter { it.isResolvable(graph) }
            .forEach { graph[it.id] = it.getCoordinate(graph) }
        locations.filterIsInstance<RelativeLocation>()
            .filterNot {graph.containsKey(it.dependency)}
            .filter { it.isDependencyResolvable(graph) }
            .forEach { graph[it.dependency] = it.getDependencyCoordinate(graph) }
        locations.filterIsInstance<BetweenLocation>()
            .filterNot { graph.containsKey(it.a) }
            .filter { it.isAResolveable(graph) }
            .forEach { graph[it.a] = it.getACoordinate(graph)}
        locations.filterIsInstance<BetweenLocation>()
            .filterNot { graph.containsKey(it.b) }
            .filter { it.isBResolveable(graph) }
            .forEach { graph[it.b] = it.getBCoordinate(graph)}
    }
    return graph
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
    fun isDependencyResolvable(graph: Map<String, GridCoordinate>): Boolean =
        graph[id] != null
    fun getDependencyCoordinate(graph: Map<String, GridCoordinate>): GridCoordinate {
        require(isDependencyResolvable(graph))
        return GridCoordinate(
            graph[id]!!.row - dRow,
            graph[id]!!.col - dCol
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
    fun isAResolveable(graph: Map<String, GridCoordinate>): Boolean =
        (graph[id] != null && graph[b] != null)
    fun isBResolveable(graph: Map<String, GridCoordinate>): Boolean =
        (graph[id] != null && graph[a] != null)
    fun getACoordinate(graph: Map<String, GridCoordinate>): GridCoordinate {
        require(isAResolveable(graph))
        val deltaRow = graph[b]!!.row - graph[id]!!.row
        val deltaCol = graph[b]!!.col - graph[id]!!.col
        return GridCoordinate(graph[id]!!.row - deltaRow, graph[id]!!.col-deltaCol)
    }
    fun getBCoordinate(graph: Map<String, GridCoordinate>): GridCoordinate {
        require(isBResolveable(graph))
        val deltaRow = graph[a]!!.row - graph[id]!!.row
        val deltaCol = graph[a]!!.col - graph[id]!!.col
        return GridCoordinate(graph[id]!!.row - deltaRow, graph[id]!!.col-deltaCol)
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

fun getPart1Result(idCoordinates: Map<String, GridCoordinate>): GridCoordinate? {
    return idCoordinates["SHOVEL"]
}

fun getPart2Result(idCoordinates: Map<String, GridCoordinate>): GridCoordinate? {
    return idCoordinates["X"]
}
