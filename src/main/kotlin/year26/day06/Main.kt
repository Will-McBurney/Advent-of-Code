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
    
    printer.endSetup()

    //Do Part 1
    val part1Result = getPart1Result(graph)
    printer.endPart1()

    //Do Part 2
    val part2Result = getPart2Result()
    printer.endPart2()

    //Display output
    printer.printResults(part1Result, part2Result)
}

fun getPart1Result(graph: Map<Int, List<Int>>): Int {
    val ids = graph.keys.toMutableSet()
    val corners = graph.filter { it.value.size == 2 }.map { it.key }
    val edges = graph.filter { it.value.size == 3 }.map { it.key }
    val gridSize = sqrt(ids.size.toDouble()).toInt()
    val travelDistance = gridSize - 2
    corners.forEach { c ->
        removeReachableIds(c, travelDistance, ids, graph)
    }
    require(ids.size == 1)
    return ids.first()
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
