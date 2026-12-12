package year26.day09

import AoCResultPrinter
import CardinalDirection
import Grid
import GridCoordinate
import Reader

const val year: Int = 26
const val day: Int = 9

enum class Trace(
    val letter: Char,
    val cost: Int,
    val openUp: Boolean,
    val openRight: Boolean,
    val openDown: Boolean,
    val openLeft: Boolean
) {
    OBSTRUCTION('#', 0, false, false, false, false),
    DAMAGED('.', 0, true, true, true, true),
    VERTICAL('|', 2, true, false, true, false),
    HORIZONTAL('-', 3, false, true, false, true),
    TOP_LEFT('F', 5, false, true, true, false),
    TOP_RIGHT('7', 7, false, false, true, true),
    BOTTOM_LEFT('L', 11, true, true, false, false),
    BOTTOM_RIGHT('J', 13, true, false, false, true);
    
    fun isOpen(direction: CardinalDirection): Boolean {
        return when (direction) {
            CardinalDirection.UP -> openUp
            CardinalDirection.LEFT -> openLeft
            CardinalDirection.DOWN -> openDown
            CardinalDirection.RIGHT -> openRight
        }
    }
    fun isClosed(direction: CardinalDirection): Boolean {
        return !isOpen(direction)
    }
    
    override fun toString(): String {
        return letter.toString()
    }
}

fun main() {
    val printer = AoCResultPrinter(year, day)

    // Read file
    val inputFilename = "input.txt"
    val lines = Reader.getLines(year, day, inputFilename)
    printer.endFileRead()
    
    // Setup
    val charToTrace: Map<Char, Trace> = Trace.entries.associateBy { it.letter }
    
    val grid: Grid<Trace> = Grid(lines.map { line ->
        line.map { charToTrace[it]!! }
            .toMutableList() }.toMutableList())
    
    
    val candidates: MutableList<MutableList<MutableSet<Trace>>> = getInitialCandidates(grid)
    
    printer.endSetup()

    //Do Part 1
    val part1Result = getPart1Result(grid, candidates)
    printer.endPart1()

    //Do Part 2
    val part2Result = getPart2Result(grid, candidates)
    printer.endPart2()

    //Display output
    printer.printResults(part1Result, part2Result)
}

fun getPart1Result(grid: Grid<Trace>, candidates: MutableList<MutableList<MutableSet<Trace>>>): Long {
    var solvedCells = -1
    while (solvedCells != grid.count { it != Trace.DAMAGED }) {
        solvedCells = grid.count { it != Trace.DAMAGED }
        grid.coordinates.filter { grid[it] == Trace.DAMAGED }.forEach { coor ->
            CardinalDirection.entries.forEach { dir ->
                val neighbor = coor.move(dir)
                if (!grid.isInBounds(neighbor) || !grid[neighbor].isOpen(dir.opposite)) {
                    candidates[coor.row][coor.col].removeAll { it.isOpen(dir)}
                }
                if (grid.isInBounds(neighbor) && grid[neighbor] != Trace.DAMAGED && grid[neighbor].isOpen(dir.opposite)) {
                    candidates[coor.row][coor.col].removeAll { it.isClosed(dir)}
                }
            }
            if (candidates[coor.row][coor.col].size == 1) {
                grid[coor] = candidates[coor.row][coor.col].single()
            }
        }
    }
    //println(grid)
    return gridCost(grid)
}

fun gridCost(grid: Grid<Trace>): Long =
    grid.coordinates.sumOf { coor ->
        val base = grid[coor].cost.toLong()
        base * (coor.row.toLong() + 1000 * coor.col.toLong() + 1)
    }

private fun getInitialCandidates(grid: Grid<Trace>): MutableList<MutableList<MutableSet<Trace>>> {
    val candidates: MutableList<MutableList<MutableSet<Trace>>> = mutableListOf()
    grid.rowIndices.forEach { r ->
        val candidatesRow = mutableListOf<MutableSet<Trace>>()
        grid.colIndices.forEach { c ->
            if (grid[r, c] == Trace.DAMAGED) {
                candidatesRow.add(
                    mutableSetOf(
                        Trace.VERTICAL, Trace.HORIZONTAL,
                        Trace.TOP_LEFT, Trace.TOP_RIGHT,
                        Trace.BOTTOM_LEFT, Trace.BOTTOM_RIGHT
                    )
                )
            } else {
                candidatesRow.add(mutableSetOf(grid[r, c]))
            }
        }
        candidates.add(candidatesRow)
    }
    return candidates
}

private fun printCandidates(candidates: MutableList<MutableList<MutableSet<Trace>>>) {
    candidates.forEach { row ->
        row.map { cell ->
            when (cell.size) {
                0 -> '!'
                1 -> cell.first()
                else -> '.'
            }
        }.forEach { print(it) }
        println()
    }
}

fun getPart2Result(grid: Grid<Trace>, candidates: MutableList<MutableList<MutableSet<Trace>>>): Long {
    var solved = -1
    while (grid.any { it == Trace.DAMAGED } || solved != grid.count { it != Trace.DAMAGED }) {
        solved = grid.count { it != Trace.DAMAGED }
        grid.coordinates.filter { grid[it] == Trace.DAMAGED }.forEach { coor ->
            val neighbors = CardinalDirection.entries.associateBy {dir -> coor.move(dir)}
            CardinalDirection.entries.forEach { dir ->
                val neighbor = coor.move(dir)
                if (grid.isInBounds(neighbor) && grid[neighbor] != Trace.OBSTRUCTION && grid[neighbor] != Trace.DAMAGED &&
                    grid[neighbor].isOpen(dir.opposite)) {
                    val pathEnd = getPathEnd(neighbor, dir, grid)
                    if (neighbors.contains(pathEnd)) {
                        candidates[coor.row][coor.col].removeAll{it.isOpen(dir) && it.isOpen(neighbors[pathEnd]!!)}
                    }
                }
            }
        }
        getPart1Result(grid, candidates)
    }
    println(grid)
    return gridCost(grid)
}

fun getPathEnd(initialCoordinate: GridCoordinate, initialDirection: CardinalDirection, grid: Grid<Trace>): GridCoordinate {
    require(grid[initialCoordinate] != Trace.DAMAGED && grid[initialCoordinate].isOpen(initialDirection.opposite)) {
        "Coor: $initialCoordinate - Dir: $initialDirection\n\n$grid\n\n"
    }
    var currentCoordinate = initialCoordinate
    var lastDirection = initialDirection
    while(grid[currentCoordinate] != Trace.DAMAGED) {
        lastDirection = CardinalDirection.entries.single { it != lastDirection.opposite && grid[currentCoordinate].isOpen(it) }
        currentCoordinate = currentCoordinate.move(lastDirection)
    }
    return currentCoordinate
}

