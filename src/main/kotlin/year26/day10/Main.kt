package year26.day10

import AoCResultPrinter
import Grid
import GridCoordinate
import Reader
import java.util.*
import kotlin.math.abs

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
    
    printer.endSetup()

    //Do Part 1
    val part1Result = getPart1Result(grids)
    printer.endPart1()

    //Do Part 2
    val part2Result = getPart2Result(grids)
    printer.endPart2()

    //Display output
    printer.printResults(part1Result, part2Result)
}

fun getPart1Result(grids: List<Grid<Char>>): Long =
    grids.map { totalRobotMoves(it) }
        .reduce(Long::times)


fun totalRobotMoves(grid: Grid<Char>):Long {
    val startingPositions = grid.coordinates.filter { grid[it] == ROBOT }
    return startingPositions.sumOf { start ->
        return@sumOf soloRobotDistance(start, grid)
    }
}

private fun soloRobotDistance(start: GridCoordinate, grid: Grid<Char>): Long {
    val queue = ArrayDeque<GridCoordinate>()
    queue.add(start)
    val visited = mutableMapOf<GridCoordinate, Long>()
    visited[start] = 0
    while (queue.isNotEmpty()) {
        val node = queue.poll()
        val cost = visited[node]!!
        val neighbors = grid.getCardinalNeighbors(node)
        if (neighbors.any { grid[it] == SHELTER }) {
            return cost + 1
        }
        neighbors.filter { grid[it] == PATH }
            .filterNot { visited.contains(it) }
            .forEach {
                visited[it] = cost + 1
                queue.add(it)
            }
    }
    throw IllegalStateException("No Shelter found")
}

fun getPart2Result(grids: MutableList<Grid<Char>>): Long =
    grids.map { groupedRobotMoves(it) }
        .apply {println(this)}
        .reduce(Long::times)

/**
 * Node class for Part 2 search where robots move in sync
 */
data class Node(
    val robots: List<GridCoordinate>,
    val moves: Long = 0
)

fun groupedRobotMoves(grid: Grid<Char>): Long {
    // assuming all robots and start positions are matching left to right
    val startPositions = grid.coordinates.filter { grid[it] == ROBOT }.sortedBy { it.col }
    val shelters = grid.coordinates.filter { grid[it] == SHELTER }.sortedBy { it.col }

    //A Star algorithm using distance traveled + manhattan distance as weight
    val startNode = Node(startPositions, 0)
    val queue = PriorityQueue<Node>(compareBy { node -> costFunction(node, shelters) })
    queue.add(startNode)
    val bestPositionCost = mutableMapOf<List<GridCoordinate>, Long>()
    bestPositionCost[startPositions] = 0
    var bestAnswer = Long.MAX_VALUE

    while (queue.isNotEmpty()) {
        val node = queue.poll()
        if (node.moves > bestPositionCost[node.robots]!!) { continue }
        if (node.robots == shelters) return node.moves
        CardinalDirection.entries.forEach { dir ->
            val newRobots = node.robots.map { robot ->
                val newCoordinate = robot.move(dir)
                if (grid[newCoordinate] == CRYSTAL) robot else newCoordinate // if would hit a wall, don't move
            }
            val newNode = Node(newRobots, node.moves + 1)
            if (bestPositionCost[newRobots] == null || bestPositionCost[newRobots]!! > node.moves + 1) {
                bestPositionCost[newRobots] = node.moves + 1
                queue.add(newNode)
            }
        }
    }

    return bestAnswer
}

fun costFunction(node: Node, shelters: List<GridCoordinate>):Long =
    node.moves + maxManhattanDistance(node.robots, shelters)

fun maxManhattanDistance(robots: List<GridCoordinate>, shelters: List<GridCoordinate>): Int =
    List(robots.size) { i ->
        abs(robots[i].row - shelters[i].row) + abs(robots[i].col - shelters[i].col)
    }.max()
