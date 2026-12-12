package year26.day10

import AoCResultPrinter
import Grid
import GridCoordinate
import Reader
import java.util.*

const val year: Int = 26
const val day: Int = 10

const val PATH = '.'
const val CRYSTAL = '#'
const val ROBOT = '@'
const val SHELTER = 'S'


fun main() {
    val printer = AoCResultPrinter(year, day)

    // Read file
    val inputFilename = "input.txt"
    val lines = Reader.getLines(year, day, inputFilename)
    printer.endFileRead()
    
    // Setup
    val grids = mutableListOf<Grid<Char>>()
    var currentGroup = mutableListOf<MutableList<Char>>()
    lines.forEach { line ->
        if (line.isEmpty()) {
            grids.add(Grid(currentGroup))
            currentGroup = mutableListOf()
        } else {
            currentGroup.add(line.toMutableList())
        }
    }
    if (currentGroup.isNotEmpty()) {
        grids.add(Grid(currentGroup))
    }
    grids.forEach { g -> println("$g\n") }
    
    printer.endSetup()

    //Do Part 1
    val part1Result = getPart1Result(grids)
    printer.endPart1()

    //Do Part 2
    val part2Result = getPart2Result()
    printer.endPart2()

    //Display output
    printer.printResults(part1Result, part2Result)
}

fun getPart1Result(grids: List<Grid<Char>>): Long =
    grids.map { solveGrid(it) }
        .apply { println(this) }
        .reduce(Long::times)


fun solveGrid(grid: Grid<Char>):Long {
    val startingPositions = grid.coordinates.filter { grid[it] == ROBOT }
    return startingPositions.sumOf { start ->
        val queue = ArrayDeque<GridCoordinate>()
        queue.add(start)
        val visited = mutableMapOf<GridCoordinate, Long>()
        visited[start] = 0
        while (queue.isNotEmpty()) {
            val node = queue.poll()
            val cost = visited[node]!!
            val neighbors = grid.getCardinalNeighbors(node)
            if (neighbors.any { grid[it] == SHELTER }) {
                println("Robot: $start - Cost: ${cost + 1}")
                return@sumOf cost + 1
            }
            neighbors.filter { grid[it] == PATH }
                .filterNot { visited.contains(it)}
                .forEach {
                    visited[it] = cost + 1
                    queue.add(it)
            }
        }
        throw IllegalStateException("No Shelter found")
    }
    
}

fun getPart2Result(): Int {
    return 0
}
