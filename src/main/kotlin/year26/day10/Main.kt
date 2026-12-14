package year26.day10

import AoCResultPrinter
import Grid
import GridCoordinate
import Reader
import java.util.*

const val year: Int = 26
const val day: Int = 10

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

    val minCosts = grids.map { g -> getMinCosts(g) }

    printer.endSetup()

    //Do Part 1
    val part1Result = getPart1Result(grids, minCosts)
    printer.endPart1()

    //Do Part 2
    val part2Result = getPart2Result(grids, minCosts)
    printer.endPart2()

    //Display output
    printer.printResults(part1Result, part2Result)
}

private fun getMinCosts(grid: Grid<Char>): Grid<Long> {
    val costToShelter = Grid(MutableList(grid.height) {
        MutableList(grid.width) {
            Long.MAX_VALUE
        }
    })
    val shelters = grid.coordinates.filter { grid[it] == SHELTER }
    shelters.forEach { shelter ->
        val queue = ArrayDeque<GridCoordinate>()
        queue.add(shelter)
        costToShelter[shelter] = 0L
        val visited = mutableSetOf<GridCoordinate>()
        while (queue.isNotEmpty()) {
            val node = queue.poll()
            val cost = costToShelter[node]
            grid.getCardinalNeighbors(node)
                .filterNot { grid[it] == CRYSTAL }
                .filterNot {it in visited}
                .forEach { neighbor ->
                    costToShelter[neighbor] = cost + 1
                    visited.add(neighbor)
                    queue.add(neighbor)
                }
        }
    }
    return costToShelter
}


fun getPart1Result(grids: List<Grid<Char>>, minCosts: List<Grid<Long>>): Long =
    grids.mapIndexed { index, grid -> totalRobotMoves(grid, minCosts[index]) }
        .reduce(Long::times)

fun totalRobotMoves(grid: Grid<Char>, minCosts: Grid<Long>):Long {
    val startingPositions = grid.coordinates.filter { grid[it] == ROBOT }
    return startingPositions.sumOf { start ->
        minCosts[start]
    }
}

fun getPart2Result(grids: MutableList<Grid<Char>>, minCosts: List<Grid<Long>>): Long =
    grids.mapIndexed { index, grid -> groupedRobotMoves(grid, minCosts[index]) }
        .reduce(Long::times)

/**
 * Node class for Part 2 search where robots move in sync
 */
data class Node(
    val robots: List<GridCoordinate>,
    val moves: Long = 0
)

fun groupedRobotMoves(grid: Grid<Char>, minCosts: Grid<Long>): Long {
    // assuming all robots and start positions are matching left to right
    val startPositions = grid.coordinates.filter { grid[it] == ROBOT }.sortedBy { it.col }
    val shelters = grid.coordinates.filter { grid[it] == SHELTER }.sortedBy { it.col }

    //A Star algorithm using distance traveled + manhattan distance as weight
    val startNode = Node(startPositions, 0)
    val queue = PriorityQueue<Node>(compareBy { node -> costFunction(node, minCosts) })
    queue.add(startNode)
    val bestPositionCost = mutableMapOf<List<GridCoordinate>, Long>()
    bestPositionCost[startPositions] = 0

    while (queue.isNotEmpty()) {
        val node = queue.poll()
        if (node.moves > bestPositionCost[node.robots]!!) { continue }
        if (node.robots == shelters) return node.moves
        CardinalDirection.entries.forEach { dir ->
            val newRobots = node.robots.map { robot ->
                val newCoordinate = robot.move(dir)
                if (grid[newCoordinate] == CRYSTAL) robot else newCoordinate // if would hit a wall, don't move
            }
            if (bestPositionCost[newRobots] == null || bestPositionCost[newRobots]!! > node.moves + 1) {
                bestPositionCost[newRobots] = node.moves + 1
                val newNode = Node(newRobots, node.moves + 1)
                queue.add(newNode)
            }
        }
    }
    return Long.MAX_VALUE
}

fun costFunction(node: Node, minCosts: Grid<Long>):Long =
    node.moves + worstRobotCost(node.robots, minCosts)

private fun worstRobotCost(robots: List<GridCoordinate>, minCosts: Grid<Long>): Long =
    robots.maxOf{ robot -> minCosts[robot] }

