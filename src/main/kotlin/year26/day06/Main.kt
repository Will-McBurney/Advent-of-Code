package year26.day06

import AoCResultPrinter
import Reader
import java.util.*
import kotlin.math.sqrt

const val year: Int = 26
const val day: Int = 6


fun main() {
    val printer = AoCResultPrinter(year, day)

    // Read file
    val inputFilename = "input.txt"
    val lines = Reader.getLines(year, day, inputFilename)
    printer.endFileRead()
    
    // Setup
    val graph: MutableMap<Int, MutableList<Int>> = mutableMapOf()
    lines.forEach { line ->
        val a = line.substringBefore("-").toInt()
        val endpoints = line.substringAfter("-")
            .split(",")
            .map { it.toInt() }
        endpoints.forEach { b ->
            if (graph[a] == null) { graph[a] = mutableListOf() }
            if (graph[b] == null) { graph[b] = mutableListOf() }
            graph[a]!!.add(b)
            graph[b]!!.add(a)
        }
    }
    
    val grid = buildGrid(graph)
    
    printer.endSetup()

    //Do Part 1
    val part1Result = getPart1Result(grid)
    printer.endPart1()

    //Do Part 2
    val part2Result = getPart2Result()
    printer.endPart2()

    //Display output
    printer.printResults(part1Result, part2Result)
}

fun buildGrid(graph: MutableMap<Int, MutableList<Int>>): Array<IntArray> {
    val sideLength = sqrt(graph.keys.size.toDouble()).toInt()
    val grid: Array<IntArray> = Array(sideLength) { IntArray(sideLength) {-1} }
    val corners = graph.filter { it.value.size == 2}.map { it.key }
    val edges = graph.filter {it.value.size == 3}.map {it.key}
    val used = mutableSetOf<Int>()
    grid[0][0] = corners.first()
    // get edges first
    // set top left corner
    used.add(grid[0][0])
    // set top edge
    repeat(sideLength - 2) { column ->
        val previous = grid[0][column]
        val next = graph[previous]!!
            .filter { !used.contains(it) }
            .first { edges.contains(it) }
        used.add(next)
        grid[0][column+1] = next
    }
    // set top right corner
    grid[0][sideLength-1] = graph[grid[0][sideLength - 2]]!!.first { corners.contains(it) }
    used.add(grid[0][sideLength-1])
    // set left edge
    repeat(sideLength - 2) { row ->
        val previous = grid[row][0]
        val next = graph[previous]!!
            .filter { !used.contains(it) }
            .first { edges.contains(it) }
        used.add(next)
        grid[row+1][0] = next
    }
    // set bottom left corner
    grid[sideLength - 1][0] = graph[grid[sideLength-2][0]]!!.first { corners.contains(it) }
    used.add(grid[sideLength - 1][0])
    
    // set rest of the grid
    for (row in 1 ..< sideLength) {
        for (column in 1 ..< sideLength) {
            val left = grid[row][column - 1]
            val up = grid[row - 1][column]
            val here: Int = graph[left]!!.filter { graph[up]!!.contains(it) }
                .first { !used.contains(it) }
            used.add(here)
            grid[row][column] = here
        }
    }
    
    println(grid.joinToString("\n") { it.contentToString() })
    return grid
}

fun getPart1Result(grid: Array<IntArray>): Int {
    val gridSize = grid.size
    return grid[gridSize / 2][gridSize / 2]
}

/**
 * Specifically uses a breadth first search or this doesn't work correctly
 */
fun removeReachableIds(
    id: Int,
    stepsRemaining: Int,
    ids: MutableSet<Int>,
    graph: Map<Int, List<Int>>,
) {
    val queue: Queue<Pair<Int,Int>> = LinkedList()
    queue.add(Pair(id, stepsRemaining))
    val visited = mutableSetOf<Int>()
    while(queue.isNotEmpty()) {
        val node = queue.poll()
        ids.remove(node.first)
        if (node.second == 0) continue
        graph[node.first]!!.forEach { next ->
            if (!visited.contains(next)) {
                visited.add(next)
                queue.add(Pair(next, node.second - 1))
            }
        }
    }
}

fun getPart2Result(): Int {
    return 0
}
